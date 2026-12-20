package com.bill.portal.mall.pay.service;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.bill.portal.mall.order.entity.MallOrder;
import com.bill.portal.mall.pay.vo.MiniAppConfigVo;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 微信小程序订阅消息发送：支付成功 / 发货 / 退款结果 / 拼团结果。
 * 未启用、未配置模板或缺少 openid 时自动跳过，不影响主业务。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallWxSubscribeService {

    private static final String TOKEN_KEY = "mall:wx:access_token";
    private static final String TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token";
    private static final String SEND_URL =
            "https://api.weixin.qq.com/cgi-bin/message/subscribe/send";
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private final IMallWechatConfigService wechatConfigService;
    private final MallUserMapper userMapper;
    private final StringRedisTemplate redis;

    private MiniAppConfigVo config() {
        return wechatConfigService.getMiniAppConfig();
    }

    private boolean enabled(MiniAppConfigVo config) {
        return Boolean.TRUE.equals(config.getSubscribeEnabled())
                && StringUtils.hasText(config.getMiniAppId())
                && StringUtils.hasText(config.getMiniAppSecret());
    }

    public boolean isEnabled() {
        return enabled(config());
    }

    public List<String> templateIds() {
        MiniAppConfigVo config = config();
        List<String> ids = new ArrayList<>();
        addIfText(ids, config.getTemplateOrderPaid());
        addIfText(ids, config.getTemplateOrderShipped());
        addIfText(ids, config.getTemplateOrderRefund());
        addIfText(ids, config.getTemplateGroupResult());
        return ids;
    }

    public void sendOrderPaid(MallOrder order) {
        if (order == null) {
            return;
        }
        Map<String, String> data = new LinkedHashMap<>();
        data.put("character_string1", order.getOrderNo());
        data.put("amount2", order.getPayPrice() == null ? "0.00" : order.getPayPrice().toPlainString());
        data.put("thing3", "商城订单");
        data.put("phrase4", "已支付");
        sendToUser(order.getUserId(), config().getTemplateOrderPaid(),
                "pages/order/detail?orderNo=" + order.getOrderNo(), data);
    }

    public void sendOrderShipped(MallOrder order) {
        if (order == null) {
            return;
        }
        Map<String, String> data = new LinkedHashMap<>();
        data.put("character_string1", order.getOrderNo());
        data.put("thing2", StringUtils.hasText(order.getDeliveryName())
                ? order.getDeliveryName() : "已发货");
        data.put("character_string3", order.getDeliveryId() == null ? "" : order.getDeliveryId());
        data.put("thing4", "商品已发出，请注意查收");
        sendToUser(order.getUserId(), config().getTemplateOrderShipped(),
                "pages/order/detail?orderNo=" + order.getOrderNo(), data);
    }

    public void sendOrderRefund(MallOrder order, BigDecimal amount, String statusText) {
        if (order == null) {
            return;
        }
        Map<String, String> data = new LinkedHashMap<>();
        data.put("character_string1", order.getOrderNo());
        data.put("amount2", amount == null ? "0.00" : amount.toPlainString());
        data.put("phrase3", statusText == null ? "已退款" : statusText);
        data.put("thing4", "售后退款进度更新");
        sendToUser(order.getUserId(), config().getTemplateOrderRefund(),
                "pages/order/detail?orderNo=" + order.getOrderNo(), data);
    }

    public void sendGroupResult(Long userId, String orderNo, boolean success, String statusText) {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("thing1", "拼团订单");
        data.put("phrase2", success ? "拼团成功" : "拼团失败");
        data.put("thing3", statusText == null
                ? (success ? "已成团，商家将尽快发货" : "未成团，订单款项将原路退回") : statusText);
        data.put("character_string4", orderNo == null ? "" : orderNo);
        sendToUser(userId, config().getTemplateGroupResult(),
                "pages/order/list", data);
    }

    public void sendToUser(Long userId, String templateId, String page, Map<String, String> data) {
        MiniAppConfigVo config = config();
        if (!enabled(config) || !StringUtils.hasText(templateId)) {
            return;
        }
        try {
            MallUser user = userId == null ? null : userMapper.selectById(userId);
            if (user == null || !StringUtils.hasText(user.getOpenid())) {
                log.debug("订阅消息跳过：用户无 openid，userId={}", userId);
                return;
            }
            String token = accessToken(config);
            if (!StringUtils.hasText(token)) {
                return;
            }
            JSONObject body = new JSONObject();
            body.set("touser", user.getOpenid());
            body.set("template_id", templateId);
            body.set("page", page);
            body.set("miniprogram_state", config.getMiniprogramState());
            body.set("lang", "zh_CN");
            JSONObject dataJson = new JSONObject();
            for (Map.Entry<String, String> entry : data.entrySet()) {
                JSONObject valueObj = new JSONObject();
                valueObj.set("value", truncate(entry.getValue(), 20));
                dataJson.set(entry.getKey(), valueObj);
            }
            body.set("data", dataJson);
            HttpRequest request = HttpRequest.newBuilder(URI.create(SEND_URL + "?access_token=" + token))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .header("User-Agent", "portal-mall")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = HTTP_CLIENT.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JSONObject result = JSONUtil.parseObj(response.body());
            int errcode = result.getInt("errcode", 0);
            if (errcode != 0) {
                log.warn("订阅消息发送失败：userId={}, templateId={}, errcode={}, errmsg={}",
                        userId, templateId, errcode, result.getStr("errmsg"));
            }
        } catch (Exception e) {
            log.warn("订阅消息发送异常：userId={}, templateId={}, msg={}",
                    userId, templateId, e.getMessage());
        }
    }

    private String accessToken(MiniAppConfigVo config) {
        String cacheKey = TOKEN_KEY + ":" + config.getMiniAppId();
        String cached = redis.opsForValue().get(cacheKey);
        if (StringUtils.hasText(cached)) {
            return cached;
        }
        try {
            String url = TOKEN_URL + "?grant_type=client_credential&appid="
                    + config.getMiniAppId() + "&secret=" + config.getMiniAppSecret();
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();
            HttpResponse<String> response = HTTP_CLIENT.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JSONObject result = JSONUtil.parseObj(response.body());
            String token = result.getStr("access_token");
            if (!StringUtils.hasText(token)) {
                log.warn("获取微信 access_token 失败：{}", response.body());
                return "";
            }
            int expiresIn = result.getInt("expires_in", 7200);
            redis.opsForValue().set(cacheKey, token,
                    Duration.ofSeconds(Math.max(60, expiresIn - 300)));
            return token;
        } catch (Exception e) {
            log.warn("获取微信 access_token 异常：{}", e.getMessage());
            return "";
        }
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max);
    }

    private void addIfText(List<String> list, String value) {
        if (StringUtils.hasText(value) && !list.contains(value)) {
            list.add(value);
        }
    }
}
