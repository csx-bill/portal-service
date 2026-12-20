package com.bill.portal.mall.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单商品明细
 */
@Data
@Schema(description = "订单商品明细")
public class OrderItemVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "明细ID")
    private Long id;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品SKU ID")
    private Long skuId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品图片")
    private String image;

    @Schema(description = "规格值组合")
    private String sku;

    @Schema(description = "成交单价")
    private BigDecimal price;

    @Schema(description = "购买数量")
    private Integer payNum;

    @Schema(description = "重量")
    private BigDecimal weight;

    @Schema(description = "体积")
    private BigDecimal volume;
}