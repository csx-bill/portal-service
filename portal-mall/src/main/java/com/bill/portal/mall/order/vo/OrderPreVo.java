package com.bill.portal.mall.order.vo;

import com.bill.portal.mall.marketing.vo.UserCouponVo;
import com.bill.portal.mall.user.entity.MallUserAddress;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 预下单结果：结算商品快照 + 默认地址 + 金额
 */
@Data
@Schema(description = "预下单结果")
public class OrderPreVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "预下单编号，提交订单时回传")
    private String preOrderNo;

    @Schema(description = "默认收货地址，没有地址时为空")
    private MallUserAddress address;

    @Schema(description = "结算商品")
    private List<OrderItemVo> items;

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

    @Schema(description = "可用优惠券（含不可用原因）")
    private List<UserCouponVo> couponList;

    @Schema(description = "系统推荐的最优优惠券ID")
    private Long bestCouponId;

    @Schema(description = "系统推荐的最优优惠券名称")
    private String bestCouponName;

    @Schema(description = "最优优惠券可抵扣金额")
    private BigDecimal bestCouponDiscount;

    @Schema(description = "可用支付方式：yue 余额，weixin 微信（入口预留）")
    private List<String> payTypes;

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