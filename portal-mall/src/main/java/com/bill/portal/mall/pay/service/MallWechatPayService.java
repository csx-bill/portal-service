package com.bill.portal.mall.pay.service;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.order.entity.MallOrder;
import com.bill.portal.mall.pay.vo.MiniAppConfigVo;
import com.bill.portal.mall.pay.vo.WechatPayConfigVo;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Duration;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 微信支付 v3（JSAPI / 小程序）封装：
 * 下单生成小程序支付参数；回调验签 + AES-GCM 解密；退款与对账查询。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallWechatPayService {

    private static final String JSAPI_URL = "https://api.mch.weixin.qq.com/v3/pay/transactions/jsapi";
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private final IMallWechatConfigService wechatConfigService;

    @Value("${mall.pay.callback-base-url:http://127.0.0.1:8089}")
    private String callbackBaseUrl;

    private WechatPayConfigVo config() {
        return wechatConfigService.getPayConfig();
    }

    /** 微信支付 AppID 统一取小程序配置 */
    private String miniAppId() {
        MiniAppConfigVo mini = wechatConfigService.getMiniAppConfig();
        return mini == null ? "" : mini.getMiniAppId();
    }

    /**
     * 生成小程序调起支付所需参数
     */
    public Map<String, String> createJsapiParams(MallOrder order, String openid) {
        if (order.getPayPrice() == null || order.getPayPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CheckedException("订单无需支付");
        }
        WechatPayConfigVo config = config();
        String appId = miniAppId();
        if (!Boolean.TRUE.equals(config.getEnabled())) {
            throw new CheckedException("微信支付未开通");
        }
        if (!StringUtils.hasText(openid)) {
            throw new CheckedException("请先使用微信登录后再支付");
        }
        validateConfig(config);
        if (!StringUtils.hasText(appId)) {
            throw new CheckedException("微信支付配置不完整");
        }
        String prepayId = prepay(order, openid, config, appId);
        return signJsapi(prepayId, config, appId);
    }

    /**
     * 微信支付原路退款，返回微信退款状态：SUCCESS / PROCESSING / ABNORMAL / CLOSED
     */
    public String refund(MallOrder order, BigDecimal amount, String outRefundNo, String reason) {
        if (amount == null || amount.signum() <= 0) {
            throw new CheckedException("退款金额必须大于0");
        }
        WechatPayConfigVo config = config();
        if (!Boolean.TRUE.equals(config.getEnabled())) {
            throw new CheckedException("微信支付未开通");
        }
        validateConfig(config);
        int refundFen = amount.multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP).intValue();
        int totalFen = (order.getPayPrice() == null ? BigDecimal.ZERO : order.getPayPrice())
                .multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).intValue();
        JSONObject body = new JSONObject();
        body.set("out_trade_no", order.getOrderNo());
        body.set("out_refund_no", outRefundNo);
        if (StringUtils.hasText(reason)) {
            body.set("reason", reason);
        }
        String refundUrl = refundNotifyUrl();
        if (StringUtils.hasText(refundUrl)) {
            body.set("notify_url", refundUrl);
        }
        JSONObject amountBody = new JSONObject();
        amountBody.set("refund", refundFen);
        amountBody.set("total", totalFen);
        amountBody.set("currency", "CNY");
        body.set("amount", amountBody);
        String bodyJson = body.toString();
        String path = "/v3/refund/domestic/refunds";
        String timeStamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonce = nonce();
        String message = "POST\n" + path + "\n" + timeStamp + "\n" + nonce + "\n" + bodyJson + "\n";
        String signature = rsaSign(message, config);
        String authorization = "WECHATPAY2-SHA256-RSA2048 "
                + "mchid=\"" + config.getMchId() + "\","
                + "nonce_str=\"" + nonce + "\","
                + "signature=\"" + signature + "\","
                + "timestamp=\"" + timeStamp + "\","
                + "serial_no=\"" + config.getMerchantSerialNo() + "\"";
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.mch.weixin.qq.com" + path))
                    .timeout(Duration.ofSeconds(10))
                    .header("Authorization", authorization)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .header("User-Agent", "portal-mall")
                    .POST(HttpRequest.BodyPublishers.ofString(bodyJson, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = HTTP_CLIENT.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JSONObject result = JSONUtil.parseObj(response.body());
            if (response.statusCode() != 200) {
                log.warn("微信支付退款失败：status={}, body={}", response.statusCode(), response.body());
                throw new CheckedException("微信退款失败：" + result.getStr("message", "请稍后重试"));
            }
            String status = result.getStr("status");
            return StringUtils.hasText(status) ? status : "PROCESSING";
        } catch (CheckedException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用微信支付退款异常", e);
            throw new CheckedException("微信退款失败，请稍后重试");
        }
    }

    /**
     * 解析微信支付回调；校验签名并解密资源，返回订单号与租户
     */
    public WechatNotifyResult parseNotify(String body, String timestamp, String nonce,
                                          String signature, String serial) {
        WechatPayConfigVo config = config();
        if (!Boolean.TRUE.equals(config.getEnabled())) {
            throw new CheckedException("微信支付未开通");
        }
        validateConfig(config);
        verifySignature(body, timestamp, nonce, signature, config);
        JSONObject root = JSONUtil.parseObj(body);
        JSONObject resource = root.getJSONObject("resource");
        if (resource == null) {
            throw new CheckedException("回调数据异常");
        }
        String plain = decryptResource(resource, config);
        JSONObject data = JSONUtil.parseObj(plain);
        boolean success = "SUCCESS".equals(data.getStr("trade_state"));
        return new WechatNotifyResult(data.getStr("out_trade_no"),
                parseLong(data.getStr("attach")), data.getStr("transaction_id"), success);
    }

    /**
     * 解析微信退款回调；校验签名并解密资源
     */
    public RefundNotifyResult parseRefundNotify(String body, String timestamp, String nonce,
                                                String signature, String serial) {
        WechatPayConfigVo config = config();
        if (!Boolean.TRUE.equals(config.getEnabled())) {
            throw new CheckedException("微信支付未开通");
        }
        validateConfig(config);
        verifySignature(body, timestamp, nonce, signature, config);
        JSONObject root = JSONUtil.parseObj(body);
        JSONObject resource = root.getJSONObject("resource");
        if (resource == null) {
            throw new CheckedException("回调数据异常");
        }
        String plain = decryptResource(resource, config);
        JSONObject data = JSONUtil.parseObj(plain);
        return new RefundNotifyResult(data.getStr("out_trade_no"),
                data.getStr("out_refund_no"), data.getStr("refund_status"));
    }

    /** 按商户订单号查询微信支付交易状态（对账用） */
    public String queryOrderTradeState(String orderNo) {
        WechatPayConfigVo config = config();
        if (!Boolean.TRUE.equals(config.getEnabled())) {
            throw new CheckedException("微信支付未开通");
        }
        validateConfig(config);
        String pathWithQuery = "/v3/pay/transactions/out-trade-no/" + orderNo
                + "?mchid=" + config.getMchId();
        JSONObject result = signedGet(pathWithQuery, config);
        return result.getStr("trade_state", "");
    }

    /** 按商户退款单号查询微信退款状态（对账用） */
    public String queryRefundStatus(String outRefundNo) {
        WechatPayConfigVo config = config();
        if (!Boolean.TRUE.equals(config.getEnabled())) {
            throw new CheckedException("微信支付未开通");
        }
        validateConfig(config);
        String pathWithQuery = "/v3/refund/domestic/refunds/" + outRefundNo;
        JSONObject result = signedGet(pathWithQuery, config);
        return result.getStr("status", "");
    }

    private JSONObject signedGet(String pathWithQuery, WechatPayConfigVo config) {
        String timeStamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonce = nonce();
        String message = "GET\n" + pathWithQuery + "\n" + timeStamp + "\n" + nonce + "\n\n";
        String signature = rsaSign(message, config);
        String authorization = "WECHATPAY2-SHA256-RSA2048 "
                + "mchid=\"" + config.getMchId() + "\","
                + "nonce_str=\"" + nonce + "\","
                + "signature=\"" + signature + "\","
                + "timestamp=\"" + timeStamp + "\","
                + "serial_no=\"" + config.getMerchantSerialNo() + "\"";
        try {
            HttpRequest request = HttpRequest.newBuilder(
                            URI.create("https://api.mch.weixin.qq.com" + pathWithQuery))
                    .timeout(Duration.ofSeconds(10))
                    .header("Authorization", authorization)
                    .header("Accept", "application/json")
                    .header("User-Agent", "portal-mall")
                    .GET()
                    .build();
            HttpResponse<String> response = HTTP_CLIENT.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JSONObject result = JSONUtil.parseObj(response.body());
            if (response.statusCode() != 200) {
                log.warn("微信支付查询失败：path={}, status={}, body={}",
                        pathWithQuery, response.statusCode(), response.body());
                throw new CheckedException("微信支付查询失败："
                        + result.getStr("message", "请稍后重试"));
            }
            return result;
        } catch (CheckedException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用微信支付查询异常：path={}", pathWithQuery, e);
            throw new CheckedException("微信支付查询失败，请稍后重试");
        }
    }

    private String prepay(MallOrder order, String openid, WechatPayConfigVo config, String appId) {
        int totalFen = order.getPayPrice()
                .multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP)
                .intValue();
        JSONObject body = new JSONObject();
        body.set("appid", appId);
        body.set("mchid", config.getMchId());
        body.set("description", "商城订单-" + order.getOrderNo());
        body.set("out_trade_no", order.getOrderNo());
        body.set("notify_url", notifyUrl());
        body.set("attach", order.getTenantId() == null ? "" : String.valueOf(order.getTenantId()));
        JSONObject amount = new JSONObject();
        amount.set("total", totalFen);
        amount.set("currency", "CNY");
        body.set("amount", amount);
        JSONObject payer = new JSONObject();
        payer.set("openid", openid);
        body.set("payer", payer);
        String bodyJson = body.toString();

        String path = "/v3/pay/transactions/jsapi";
        String timeStamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonce = nonce();
        String message = "POST\n" + path + "\n" + timeStamp + "\n" + nonce + "\n" + bodyJson + "\n";
        String signature = rsaSign(message, config);
        String authorization = "WECHATPAY2-SHA256-RSA2048 "
                + "mchid=\"" + config.getMchId() + "\","
                + "nonce_str=\"" + nonce + "\","
                + "signature=\"" + signature + "\","
                + "timestamp=\"" + timeStamp + "\","
                + "serial_no=\"" + config.getMerchantSerialNo() + "\"";
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(JSAPI_URL))
                    .timeout(Duration.ofSeconds(10))
                    .header("Authorization", authorization)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .header("User-Agent", "portal-mall")
                    .POST(HttpRequest.BodyPublishers.ofString(bodyJson, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = HTTP_CLIENT.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JSONObject result = JSONUtil.parseObj(response.body());
            String prepayId = result.getStr("prepay_id");
            if (response.statusCode() != 200 || !StringUtils.hasText(prepayId)) {
                log.warn("微信支付下单失败：status={}, body={}", response.statusCode(), response.body());
                throw new CheckedException("微信支付下单失败："
                        + result.getStr("message", "请稍后重试"));
            }
            return prepayId;
        } catch (CheckedException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用微信支付下单异常", e);
            throw new CheckedException("微信支付下单失败，请稍后重试");
        }
    }

    private Map<String, String> signJsapi(String prepayId, WechatPayConfigVo config, String appId) {
        String timeStamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonce = nonce();
        String pkg = "prepay_id=" + prepayId;
        String message = appId + "\n" + timeStamp + "\n" + nonce + "\n" + pkg + "\n";
        String paySign = rsaSign(message, config);
        Map<String, String> params = new LinkedHashMap<>();
        params.put("appId", appId);
        params.put("timeStamp", timeStamp);
        params.put("nonceStr", nonce);
        params.put("package", pkg);
        params.put("signType", "RSA");
        params.put("paySign", paySign);
        return params;
    }

    private void verifySignature(String body, String timestamp, String nonce, String signature,
                                 WechatPayConfigVo config) {
        if (!StringUtils.hasText(signature) || !StringUtils.hasText(timestamp) || !StringUtils.hasText(nonce)) {
            throw new CheckedException("回调签名缺失");
        }
        if (!StringUtils.hasText(config.getPlatformCertPath())) {
            throw new CheckedException("未配置微信支付平台证书");
        }
        try {
            X509Certificate cert = loadCertificate(config.getPlatformCertPath());
            PublicKey publicKey = cert.getPublicKey();
            String message = timestamp + "\n" + nonce + "\n" + body + "\n";
            Signature verifier = Signature.getInstance("SHA256withRSA");
            verifier.initVerify(publicKey);
            verifier.update(message.getBytes(StandardCharsets.UTF_8));
            if (!verifier.verify(Base64.getDecoder().decode(signature))) {
                throw new CheckedException("回调验签失败");
            }
        } catch (CheckedException e) {
            throw e;
        } catch (Exception e) {
            log.error("微信支付回调验签异常", e);
            throw new CheckedException("回调验签失败");
        }
    }

    private String decryptResource(JSONObject resource, WechatPayConfigVo config) {
        try {
            String ciphertext = resource.getStr("ciphertext");
            String nonce = resource.getStr("nonce");
            String aad = resource.getStr("associated_data");
            SecretKeySpec key = new SecretKeySpec(
                    config.getApiV3Key().getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key,
                    new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8)));
            if (StringUtils.hasText(aad)) {
                cipher.updateAAD(aad.getBytes(StandardCharsets.UTF_8));
            }
            byte[] plain = cipher.doFinal(Base64.getDecoder().decode(ciphertext));
            return new String(plain, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("微信支付回调解密失败", e);
            throw new CheckedException("回调解密失败");
        }
    }

    private String rsaSign(String message, WechatPayConfigVo config) {
        try {
            PrivateKey privateKey = loadPrivateKey(config.getPrivateKeyPath());
            Signature signer = Signature.getInstance("SHA256withRSA");
            signer.initSign(privateKey);
            signer.update(message.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(signer.sign());
        } catch (Exception e) {
            log.error("微信支付签名异常", e);
            throw new CheckedException("微信支付签名失败");
        }
    }

    private PrivateKey loadPrivateKey(String path) throws Exception {
        String pem = Files.readString(Path.of(path), StandardCharsets.UTF_8)
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        byte[] bytes = Base64.getDecoder().decode(pem);
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(bytes));
    }

    private X509Certificate loadCertificate(String path) throws Exception {
        try (InputStream in = Files.newInputStream(Path.of(path))) {
            CertificateFactory factory = CertificateFactory.getInstance("X.509");
            return (X509Certificate) factory.generateCertificate(in);
        }
    }

    /** 支付 / 退款回调地址由固定域名配置拼接，仅服务端内部使用 */
    private String callbackBase() {
        String base = callbackBaseUrl == null ? "" : callbackBaseUrl.trim();
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base;
    }

    private String notifyUrl() {
        return callbackBase() + "/mall/pay/wechat/notify";
    }

    private String refundNotifyUrl() {
        return callbackBase() + "/mall/pay/wechat/refund/notify";
    }

    private void validateConfig(WechatPayConfigVo config) {
        if (!StringUtils.hasText(config.getMchId())
                || !StringUtils.hasText(config.getApiV3Key())
                || !StringUtils.hasText(config.getMerchantSerialNo())
                || !StringUtils.hasText(config.getPrivateKeyPath())
                || !StringUtils.hasText(callbackBase())) {
            throw new CheckedException("微信支付配置不完整");
        }
    }

    private String nonce() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private Long parseLong(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 微信支付回调解析结果
     */
    @Data
    public static class WechatNotifyResult {
        private final String orderNo;
        private final Long tenantId;
        private final String transactionId;
        private final boolean success;
    }

    /**
     * 微信退款回调解析结果
     */
    @Data
    public static class RefundNotifyResult {
        private final String orderNo;
        private final String outRefundNo;
        private final String refundStatus;
    }
}
