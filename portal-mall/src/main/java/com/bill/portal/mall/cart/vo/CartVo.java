package com.bill.portal.mall.cart.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 购物车行视图（联表商品与 SKU；有效性实时计算）
 */
@Data
@Schema(description = "购物车行")
public class CartVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "购物车ID")
    private Long id;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品SKU ID")
    private Long skuId;

    @Schema(description = "商品数量")
    private Integer cartNum;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品图片（SKU 图优先）")
    private String image;

    @Schema(description = "规格值组合")
    private String sku;

    @Schema(description = "SKU 售价")
    private BigDecimal price;

    @Schema(description = "SKU 库存")
    private Integer stock;

    @Schema(description = "是否有效：商品上架且 SKU 上架且有库存")
    private Boolean attrStatus;
}
