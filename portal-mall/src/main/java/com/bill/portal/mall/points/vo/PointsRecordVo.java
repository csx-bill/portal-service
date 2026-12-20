package com.bill.portal.mall.points.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分兑换记录行
 */
@Data
@Schema(description = "积分兑换记录行")
public class PointsRecordVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "兑换记录ID")
    private Long id;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "兑换商品ID")
    private Long goodsId;

    @Schema(description = "兑换商品名称")
    private String goodsName;

    @Schema(description = "消耗积分")
    private Integer pointsUsed;

    @Schema(description = "补付现金")
    private BigDecimal cashPaid;

    @Schema(description = "数量")
    private Integer num;

    @Schema(description = "状态：paid 已支付，cancelled 已取消，refunded 已退款")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
