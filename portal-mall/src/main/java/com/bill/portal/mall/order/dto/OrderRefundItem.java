package com.bill.portal.mall.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单申请退款商品明细（按订单项 / 数量部分退款）
 */
@Data
@Schema(description = "订单申请退款商品明细")
public class OrderRefundItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单商品明细ID（mall_order_info.id）")
    private Long orderInfoId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "SKU ID")
    private Long skuId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品图片")
    private String image;

    @Schema(description = "规格")
    private String sku;

    @Schema(description = "成交单价")
    private BigDecimal price;

    @Schema(description = "退款数量")
    private Integer num;

    @Schema(description = "该项退款金额")
    private BigDecimal amount;
}
