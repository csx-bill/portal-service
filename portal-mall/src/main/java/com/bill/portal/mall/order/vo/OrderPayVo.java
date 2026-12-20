package com.bill.portal.mall.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 支付结果
 */
@Data
@Schema(description = "支付结果")
public class OrderPayVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "支付方式")
    private String payType;

    @Schema(description = "支付金额")
    private BigDecimal payPrice;

    @Schema(description = "是否已支付")
    private Boolean paid;

    @Schema(description = "微信支付调起参数（仅微信支付返回）")
    private Map<String, String> payParams;
}