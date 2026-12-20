package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 下单选券校验结果
 */
@Data
@AllArgsConstructor
@Schema(description = "下单选券校验结果")
public class CouponUseResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户优惠券ID")
    private Long couponId;

    @Schema(description = "优惠券批次ID")
    private Long couponBatchId;

    @Schema(description = "优惠券名称")
    private String name;

    @Schema(description = "抵扣金额")
    private BigDecimal discount;
}