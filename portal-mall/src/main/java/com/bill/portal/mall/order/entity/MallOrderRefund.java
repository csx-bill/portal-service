package com.bill.portal.mall.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单售后单（支持同一订单多次部分退款）
 */
@Data
@TableName("mall_order_refund")
@Schema(description = "订单售后单")
public class MallOrderRefund extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String refundNo;

    private Long orderId;

    private String orderNo;

    private Long userId;

    /** 1 仅退款，2 退货退款 */
    private Integer refundType;

    /** 0 待审核，1 待退货，2 待收货，3 退款中，4 已退款，5 已拒绝，6 已关闭 */
    private Integer status;

    private BigDecimal amount;

    private String reason;

    private String explainText;

    private String images;

    private String returnDeliveryName;

    private String returnDeliveryId;

    private LocalDateTime returnDeliveryTime;

    private String adminRemark;

    private String payType;

    private String platformRefundNo;

    private LocalDateTime auditTime;

    private LocalDateTime refundTime;

    private Long tenantId;
}
