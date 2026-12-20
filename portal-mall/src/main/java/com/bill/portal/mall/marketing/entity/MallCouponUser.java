package com.bill.portal.mall.marketing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户优惠券（领取记录）
 * <p>
 * status：0 未使用，1 已使用，2 已过期；每人每券只能领取一张。
 */
@Data
@TableName(value = "mall_coupon_user", autoResultMap = true)
@Schema(description = "用户优惠券")
public class MallCouponUser extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "用户优惠券ID")
    private Long id;

    @Schema(description = "优惠券ID（mall_coupon.id）")
    private Long couponId;

    @Schema(description = "用户ID（mall_user.id）")
    private Long userId;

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

    @Schema(description = "使用订单ID（mall_order.id）")
    private Long orderId;

    @Schema(description = "租户ID")
    private Long tenantId;
}