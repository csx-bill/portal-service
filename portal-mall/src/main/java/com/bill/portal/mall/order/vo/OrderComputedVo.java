package com.bill.portal.mall.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 换地址后的金额重算结果
 */
@Data
@Schema(description = "订单金额重算结果")
public class OrderComputedVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品总数")
    private Integer totalNum;

    @Schema(description = "商品总价")
    private BigDecimal proTotalPrice;

    @Schema(description = "运费")
    private BigDecimal totalPostage;

    @Schema(description = "应付金额")
    private BigDecimal payPrice;

    @Schema(description = "优惠券抵扣金额")
    private BigDecimal couponPrice;

    @Schema(description = "满减优惠金额")
    private BigDecimal fullReductionPrice;

    @Schema(description = "满减活动名称")
    private String fullReductionName;

    @Schema(description = "已选用户优惠券ID")
    private Long couponId;

    @Schema(description = "是否开启积分抵扣")
    private Boolean deductEnabled;

    @Schema(description = "多少积分抵扣 1 元")
    private Integer deductRate;

    @Schema(description = "单笔订单最高抵扣比例（%）")
    private Integer deductMaxPercent;

    @Schema(description = "当前用户可用积分")
    private Integer userIntegral;

    @Schema(description = "本单最多可用积分")
    private Integer maxPointsUsable;

    @Schema(description = "本单积分最多可抵扣金额")
    private BigDecimal maxPointsDeductPrice;

    @Schema(description = "已使用积分抵扣的积分数")
    private Integer pointsDeduct;

    @Schema(description = "积分抵扣金额")
    private BigDecimal pointsDeductPrice;
}