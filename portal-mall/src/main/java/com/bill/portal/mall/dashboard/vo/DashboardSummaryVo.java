package com.bill.portal.mall.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 后台数据看板汇总
 */
@Data
@Schema(description = "后台数据看板汇总")
public class DashboardSummaryVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "今日销售额")
    private BigDecimal todaySales = BigDecimal.ZERO;

    @Schema(description = "今日支付订单数")
    private Long todayPaidOrders = 0L;

    @Schema(description = "今日下单数")
    private Long todayOrders = 0L;

    @Schema(description = "今日新增用户")
    private Long todayNewUsers = 0L;

    @Schema(description = "累计销售额")
    private BigDecimal totalSales = BigDecimal.ZERO;

    @Schema(description = "累计支付订单数")
    private Long totalPaidOrders = 0L;

    @Schema(description = "累计订单数")
    private Long totalOrders = 0L;

    @Schema(description = "累计用户数")
    private Long totalUsers = 0L;

    @Schema(description = "平均客单价")
    private BigDecimal avgOrderPrice = BigDecimal.ZERO;

    @Schema(description = "待发货订单")
    private Long pendingShip = 0L;

    @Schema(description = "待处理退款")
    private Long pendingRefund = 0L;

    @Schema(description = "商品总数")
    private Long totalProducts = 0L;

    @Schema(description = "库存预警商品数（库存 <= 10）")
    private Long lowStockProducts = 0L;
}
