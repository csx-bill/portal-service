package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户优惠券（我的券 / 结算可用券）
 */
@Data
@Schema(description = "用户优惠券")
public class UserCouponVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户优惠券ID，下单时传 couponId")
    private Long id;

    @Schema(description = "优惠券批次ID")
    private Long couponId;

    @Schema(description = "优惠券名称")
    private String name;

    @Schema(description = "面值")
    private BigDecimal money;

    @Schema(description = "最低消费，0 表示无门槛")
    private BigDecimal minPrice;

    @Schema(description = "使用类型：1 全场通用，2 商品券，3 品类券")
    private Integer useType;

    @Schema(description = "状态：0 未使用，1 已使用，2 已过期")
    private Integer status;

    @Schema(description = "领取时间")
    private LocalDateTime receiveTime;

    @Schema(description = "可用开始时间")
    private LocalDateTime startTime;

    @Schema(description = "可用结束时间")
    private LocalDateTime endTime;

    @Schema(description = "使用时间")
    private LocalDateTime useTime;

    @Schema(description = "使用订单ID")
    private Long orderId;

    @Schema(description = "当前订单是否可用")
    private Boolean usable;

    @Schema(description = "不可用原因")
    private String reason;

    @Schema(description = "当前订单预计抵扣金额")
    private BigDecimal discount;
}