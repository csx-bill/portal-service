package com.bill.portal.mall.order.vo;

import com.bill.portal.mall.order.dto.OrderRefundItem;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 售后单视图
 */
@Data
@Schema(description = "售后单视图")
public class OrderRefundVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String refundNo;

    private Long orderId;

    private String orderNo;

    private Long userId;

    private Integer refundType;

    private Integer status;

    @Schema(description = "状态文案")
    private String statusText;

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

    private LocalDateTime createTime;

    private List<OrderRefundItem> items = new ArrayList<>();
}
