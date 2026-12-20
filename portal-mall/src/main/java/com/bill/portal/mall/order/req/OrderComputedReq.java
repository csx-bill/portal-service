package com.bill.portal.mall.order.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 换地址重算订单金额
 */
@Data
@Schema(description = "换地址重算订单金额")
public class OrderComputedReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "预下单编号不能为空")
    @Schema(description = "预下单编号")
    private String preOrderNo;

    @NotNull(message = "请选择收货地址")
    @Schema(description = "收货地址 ID")
    private Long addressId;

    @Schema(description = "用户优惠券ID（mall_coupon_user.id），不传不使用优惠券")
    private Long couponId;

    @Schema(description = "是否使用积分抵扣")
    private Boolean usePoints;
}
