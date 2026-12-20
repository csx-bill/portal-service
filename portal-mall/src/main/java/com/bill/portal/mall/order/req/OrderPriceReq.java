package com.bill.portal.mall.order.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单改价
 */
@Data
@Schema(description = "订单改价")
public class OrderPriceReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请填写修改后的支付金额")
    @DecimalMin(value = "0.01", message = "支付金额不能小于 0.01 元")
    @Digits(integer = 10, fraction = 2, message = "支付金额最多两位小数")
    @Schema(description = "修改后的实际支付金额")
    private BigDecimal payPrice;
}