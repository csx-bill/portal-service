package com.bill.portal.mall.order.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单支付
 */
@Data
@Schema(description = "订单支付")
public class OrderPayReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "订单号不能为空")
    @Schema(description = "订单号")
    private String orderNo;

    @NotBlank(message = "请选择支付方式")
    @Schema(description = "支付方式：yue 余额，weixin 微信（入口预留）")
    private String payType;
}