package com.bill.portal.mall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 商品 SKU
 */
@Data
@Schema(description = "商品 SKU")
public class ProductSkuVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品属性索引值（attr_value|attr_value[|....]）")
    private String suk;

    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "售价")
    private BigDecimal price;

    @Schema(description = "图片")
    private String image;

    @Schema(description = "成本价")
    private BigDecimal cost;

    @Schema(description = "商品条码")
    private String barCode;

    @Schema(description = "原价（市场价）")
    private BigDecimal otPrice;

    @Schema(description = "重量")
    private BigDecimal weight;

    @Schema(description = "体积")
    private BigDecimal volume;

    @Schema(description = "属性对应关系，如 {\"尺码\": \"2XL\"}")
    private Map<String, String> attrValue;

    @Schema(description = "属性数组（suk 按逗号拆分，前端使用）")
    private String[] attrArr;

    @Schema(description = "是否默认")
    private Boolean isDefault;

    @Schema(description = "是否显示")
    private Boolean isShow;
}
