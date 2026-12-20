package com.bill.portal.mall.order.logistics;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.order.entity.MallOrder;
import com.bill.portal.mall.order.vo.LogisticsVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单物流轨迹查询：支持 mock 与快递100实时查询
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallLogisticsService {

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final MallLogisticsProperties properties;

    public LogisticsVo query(MallOrder order) {
        if (order == null || !StringUtils.hasText(order.getDeliveryId())) {
            throw new CheckedException("订单尚未发货，暂无物流信息");
        }
        if (properties.isMockEnabled() || "mock".equalsIgnoreCase(properties.getProvider())) {
            return mockTrace(order);
        }
        if (!"kuaidi100".equalsIgnoreCase(properties.getProvider())) {
            throw new CheckedException("不支持的物流查询通道：" + properties.getProvider());
        }
        return queryKuaidi100(order);
    }

    private LogisticsVo mockTrace(MallOrder order) {
        LogisticsVo vo = new LogisticsVo();
        vo.setDeliveryName(order.getDeliveryName());
        vo.setDeliveryId(order.getDeliveryId());
        vo.setCompany(order.getDeliveryName());
        boolean signed = order.getStatus() != null && order.getStatus() >= 2;
        vo.setState(signed ? "3" : "0");
        vo.setStateText(signed ? "已签收" : "运输中");
        LocalDateTime base = order.getUpdateTime() == null
                ? LocalDateTime.now() : order.getUpdateTime();
        List<LogisticsVo.Trace> traces = new ArrayList<>();
        traces.add(trace(base.minusHours(8), "【深圳市】快件已由 " + order.getDeliveryName()
                + " 揽收，快递员：张师傅 138****8000"));
        traces.add(trace(base.minusHours(5), "【深圳市】快件已离开深圳转运中心，发往目的地"));
        traces.add(trace(base.minusHours(1), "【目的地】快件已到达当地网点，正在派送中"));
        if (signed) {
            traces.add(trace(base, "【目的地】快件已签收，签收人：本人，感谢使用"));
        }
        vo.setTraces(traces);
        return vo;
    }

    private LogisticsVo.Trace trace(LocalDateTime time, String context) {
        LogisticsVo.Trace trace = new LogisticsVo.Trace();
        trace.setTime(time.format(TIME_FORMATTER));
        trace.setContext(context);
        return trace;
    }

    private LogisticsVo queryKuaidi100(MallOrder order) {
        if (!StringUtils.hasText(properties.getKey()) || !StringUtils.hasText(properties.getCustomer())) {
            throw new CheckedException("物流查询通道配置不完整");
        }
        String com = StringUtils.hasText(order.getDeliveryCode())
                ? order.getDeliveryCode() : guessCompanyCode(order.getDeliveryName());
        if (!StringUtils.hasText(com)) {
            throw new CheckedException("暂不支持该快递公司轨迹查询");
        }
        JSONObject param = new JSONObject();
        param.set("com", com);
        param.set("num", order.getDeliveryId());
        String paramJson = param.toString();
        String sign = SecureUtil.md5(paramJson + properties.getKey() + properties.getCustomer())
                .toUpperCase();
        String body = "customer=" + encode(properties.getCustomer())
                + "&sign=" + encode(sign)
                + "&param=" + encode(paramJson);
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(properties.getEndpoint()))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .header("User-Agent", "portal-mall")
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = HTTP_CLIENT.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            String responseBody = response.body();
            if (!StringUtils.hasText(responseBody)) {
                throw new CheckedException("物流接口返回为空");
            }
            if (responseBody.startsWith("[")) {
                throw new CheckedException("物流查询失败：" + responseBody);
            }
            JSONObject result = JSONUtil.parseObj(responseBody);
            String message = result.getStr("message");
            if (StringUtils.hasText(message) && !"ok".equalsIgnoreCase(message)) {
                throw new CheckedException("物流查询失败：" + message);
            }
            LogisticsVo vo = new LogisticsVo();
            vo.setDeliveryName(order.getDeliveryName());
            vo.setDeliveryId(order.getDeliveryId());
            vo.setCompany(StringUtils.hasText(result.getStr("com"))
                    ? result.getStr("com") : order.getDeliveryName());
            String state = result.getStr("state", "0");
            vo.setState(state);
            vo.setStateText(stateText(state));
            List<LogisticsVo.Trace> traces = new ArrayList<>();
            JSONArray data = result.getJSONArray("data");
            if (data != null) {
                for (int i = 0; i < data.size(); i++) {
                    JSONObject item = data.getJSONObject(i);
                    LogisticsVo.Trace trace = new LogisticsVo.Trace();
                    trace.setTime(item.getStr("ftime", item.getStr("time", "")));
                    trace.setContext(item.getStr("context", ""));
                    traces.add(trace);
                }
            }
            vo.setTraces(traces);
            return vo;
        } catch (CheckedException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用快递100轨迹查询异常", e);
            throw new CheckedException("物流查询失败，请稍后重试");
        }
    }

    private String guessCompanyCode(String name) {
        if (!StringUtils.hasText(name)) {
            return "";
        }
        if (name.contains("顺丰")) return "shunfeng";
        if (name.contains("圆通")) return "yuantong";
        if (name.contains("中通")) return "zhongtong";
        if (name.contains("韵达")) return "yunda";
        if (name.contains("申通")) return "shentong";
        if (name.contains("极兔")) return "jtexpress";
        if (name.contains("邮政") || name.contains("EMS")) return "youzhengguonei";
        if (name.contains("京东")) return "jd";
        return "";
    }

    private String stateText(String state) {
        return switch (state == null ? "" : state) {
            case "0" -> "运输中";
            case "1" -> "已揽收";
            case "2" -> "疑难件";
            case "3" -> "已签收";
            case "4" -> "退签";
            case "5" -> "派件中";
            case "6" -> "退回";
            default -> "运输中";
        };
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
