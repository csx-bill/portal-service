package com.bill.portal.mall.order.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.order.req.OrderPayReq;
import com.bill.portal.mall.order.service.IMallOrderAfterSaleService;
import com.bill.portal.mall.order.service.IMallOrderService;
import com.bill.portal.mall.order.vo.OrderPayVo;
import com.bill.portal.mall.pay.service.MallWechatPayService;
import com.bill.portal.mall.user.support.MallUserAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 订单支付（商城用户侧，mall-mini 令牌）
 */
@Slf4j
@Tag(name = "商城-支付")
@Validated
@RestController
@RequestMapping("/mall/pay")
@AllArgsConstructor
public class MallPayController {

    private final IMallOrderService orderService;
    private final IMallOrderAfterSaleService afterSaleService;
    private final MallWechatPayService wechatPayService;

    @PostMapping
    @SaCheckLogin
    @Operation(summary = "支付订单", description = "yue 余额支付；weixin 返回小程序调起支付参数（支付回调后置已支付）")
    public R<OrderPayVo> pay(@Valid @RequestBody OrderPayReq req) {
        return R.success(orderService.pay(MallUserAuth.currentUserId(),
                req.getOrderNo(), req.getPayType()));
    }

    @PostMapping("/wechat/notify")
    @Operation(summary = "微信支付回调", description = "匿名接口，验签解密后标记订单已支付")
    public Map<String, String> wechatNotify(
            @RequestBody String body,
            @RequestHeader(value = "Wechatpay-Timestamp", required = false) String timestamp,
            @RequestHeader(value = "Wechatpay-Nonce", required = false) String nonce,
            @RequestHeader(value = "Wechatpay-Signature", required = false) String signature,
            @RequestHeader(value = "Wechatpay-Serial", required = false) String serial) {
        Map<String, String> response = new LinkedHashMap<>();
        try {
            MallWechatPayService.WechatNotifyResult result =
                    wechatPayService.parseNotify(body, timestamp, nonce, signature, serial);
            if (StringUtils.hasText(result.getOrderNo()) && result.isSuccess()) {
                orderService.markWechatPaid(result.getOrderNo(), result.getTenantId(),
                        result.getTransactionId());
            }
            response.put("code", "SUCCESS");
            response.put("message", "成功");
        } catch (CheckedException e) {
            log.warn("微信支付回调处理失败：{}", e.getMessage());
            response.put("code", "FAIL");
            response.put("message", e.getMessage() == null ? "处理失败" : e.getMessage());
        } catch (Exception e) {
            log.error("微信支付回调异常", e);
            response.put("code", "FAIL");
            response.put("message", "处理失败");
        }
        return response;
    }

    @PostMapping("/wechat/refund/notify")
    @Operation(summary = "微信退款回调", description = "匿名接口，验签解密后更新订单退款状态")
    public Map<String, String> wechatRefundNotify(
            @RequestBody String body,
            @RequestHeader(value = "Wechatpay-Timestamp", required = false) String timestamp,
            @RequestHeader(value = "Wechatpay-Nonce", required = false) String nonce,
            @RequestHeader(value = "Wechatpay-Signature", required = false) String signature,
            @RequestHeader(value = "Wechatpay-Serial", required = false) String serial) {
        Map<String, String> response = new LinkedHashMap<>();
        try {
            MallWechatPayService.RefundNotifyResult result =
                    wechatPayService.parseRefundNotify(body, timestamp, nonce, signature, serial);
            if (StringUtils.hasText(result.getOrderNo())) {
                orderService.markWechatRefundResult(result.getOrderNo(),
                        result.getOutRefundNo(), result.getRefundStatus(), null);
            }
            if (StringUtils.hasText(result.getOutRefundNo())) {
                afterSaleService.handleWechatRefundNotify(result.getOutRefundNo(),
                        result.getRefundStatus());
            }
            response.put("code", "SUCCESS");
            response.put("message", "成功");
        } catch (CheckedException e) {
            log.warn("微信退款回调处理失败：{}", e.getMessage());
            response.put("code", "FAIL");
            response.put("message", e.getMessage() == null ? "处理失败" : e.getMessage());
        } catch (Exception e) {
            log.error("微信退款回调异常", e);
            response.put("code", "FAIL");
            response.put("message", "处理失败");
        }
        return response;
    }
}
