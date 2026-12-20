package com.bill.portal.mall.user.sms;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.bill.portal.common.core.exception.CheckedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * 阿里云短信 SendSms 接口（RPC 签名，无额外 SDK 依赖）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AliyunSmsSender {

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private static final DateTimeFormatter UTC_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");

    private final MallSmsProperties properties;

    public void send(String phone, String code) {
        if (!StringUtils.hasText(properties.getAccessKeyId())
                || !StringUtils.hasText(properties.getAccessKeySecret())
                || !StringUtils.hasText(properties.getSignName())
                || !StringUtils.hasText(properties.getTemplateCode())) {
            throw new CheckedException("短信通道配置不完整");
        }
        Map<String, String> params = new TreeMap<>();
        params.put("AccessKeyId", properties.getAccessKeyId());
        params.put("Action", "SendSms");
        params.put("Format", "JSON");
        params.put("PhoneNumbers", phone);
        params.put("RegionId", properties.getRegionId());
        params.put("SignName", properties.getSignName());
        params.put("SignatureMethod", "HMAC-SHA1");
        params.put("SignatureNonce", UUID.randomUUID().toString());
        params.put("SignatureVersion", "1.0");
        params.put("TemplateCode", properties.getTemplateCode());
        JSONObject templateParam = new JSONObject();
        templateParam.set(properties.getTemplateParamName(), code);
        params.put("TemplateParam", templateParam.toString());
        params.put("Timestamp", ZonedDateTime.now(ZoneOffset.UTC).format(UTC_FORMATTER));
        params.put("Version", "2017-05-25");
        String signature = sign(params, properties.getAccessKeySecret());
        params.put("Signature", signature);

        StringBuilder query = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (query.length() > 0) {
                query.append('&');
            }
            query.append(percentEncode(entry.getKey()))
                    .append('=')
                    .append(percentEncode(entry.getValue()));
        }
        String url = properties.getEndpoint();
        if (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url + "/?" + query))
                    .timeout(Duration.ofSeconds(10))
                    .header("User-Agent", "portal-mall")
                    .GET()
                    .build();
            HttpResponse<String> response = HTTP_CLIENT.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JSONObject body = JSONUtil.parseObj(response.body());
            String resultCode = body.getStr("Code");
            if (!"OK".equalsIgnoreCase(resultCode)) {
                log.warn("阿里云短信发送失败：phone={}, code={}, message={}",
                        maskPhone(phone), resultCode, body.getStr("Message"));
                throw new CheckedException("短信发送失败："
                        + (StringUtils.hasText(body.getStr("Message"))
                        ? body.getStr("Message") : "请稍后重试"));
            }
            log.info("阿里云短信发送成功：phone={}, bizId={}", maskPhone(phone),
                    body.getStr("BizId"));
        } catch (CheckedException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用阿里云短信异常", e);
            throw new CheckedException("短信发送失败，请稍后重试");
        }
    }

    private String sign(Map<String, String> params, String accessKeySecret) {
        StringBuilder query = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (query.length() > 0) {
                query.append('&');
            }
            query.append(percentEncode(entry.getKey()))
                    .append('=')
                    .append(percentEncode(entry.getValue()));
        }
        String stringToSign = "GET&" + percentEncode("/") + "&" + percentEncode(query.toString());
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec((accessKeySecret + "&").getBytes(StandardCharsets.UTF_8),
                    "HmacSHA1"));
            return Base64.getEncoder().encodeToString(
                    mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new CheckedException("短信签名计算失败");
        }
    }

    private String percentEncode(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8)
                    .replace("+", "%20")
                    .replace("*", "%2A")
                    .replace("%7E", "~");
        } catch (Exception e) {
            return value;
        }
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone == null ? "" : phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
