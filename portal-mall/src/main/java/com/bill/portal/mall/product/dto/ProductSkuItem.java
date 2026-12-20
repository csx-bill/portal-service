package com.bill.portal.mall.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 商品 SKU 项
 */
@Data
@Schema(description = "商品 SKU 项")
public class ProductSkuItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID|修改时传原值则保留该 SKU（其它模块按 SKU id 关联），不传或为空则新增")
    private Long id;

    @NotNull(message = "商品规格属性库存不能为空")
    @DecimalMin(value = "0", message = "库存不能小于0")
    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "sku")
    private String suk;

    @NotNull(message = "规格属性金额不能为空")
    @DecimalMin(value = "0", message = "金额不能小于0")
    @Schema(description = "售价")
    private BigDecimal price;

    @NotBlank(message = "商品规格属性图片不能为空")
    @Schema(description = "图片")
    private String image;

    @NotNull(message = "规格属性成本价不能为空")
    @DecimalMin(value = "0", message = "成本价不能小于0")
    @Schema(description = "成本价")
    private BigDecimal cost;

    @NotNull(message = "规格属性原价不能为空")
    @DecimalMin(value = "0", message = "原价不能小于0")
    @Schema(description = "原价（划线价）")
    private BigDecimal otPrice;

    @NotNull(message = "规格属性重量不能为空")
    @DecimalMin(value = "0", message = "重量不能小于0")
    @Schema(description = "重量（KG）")
    private BigDecimal weight;

    @NotNull(message = "规格属性体积不能为空")
    @DecimalMin(value = "0", message = "体积不能小于0")
    @Schema(description = "体积（m³）")
    private BigDecimal volume;

    @NotEmpty(message = "attrValue不能为空")
    @Schema(description = "属性对应关系，如 {\"尺码\": \"2XL\", \"颜色\": \"白色\"}")
    private Map<String, String> attrValue;

    @Schema(description = "商品条码")
    private String barCode;

    @Schema(description = "是否默认")
    private Boolean isDefault;

    @Schema(description = "是否显示")
    private Boolean isShow;
}
