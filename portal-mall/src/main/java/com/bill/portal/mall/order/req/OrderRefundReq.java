package com.bill.portal.mall.order.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 管理端立即退款
 */
@Data
@Schema(description = "管理端立即退款")
public class OrderRefundReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请填写退款金额")
    @DecimalMin(value = "0.01", message = "退款金额不能小于 0.01 元")
    @Digits(integer = 10, fraction = 2, message = "退款金额最多两位小数")
    @Schema(description = "退款金额")
    private BigDecimal amount;
}