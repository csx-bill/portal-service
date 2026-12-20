package com.bill.portal.mall.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * SKU 加库存项
 */
@Data
@Schema(description = "SKU 加库存项")
public class ProductStockItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "商品规格属性ID不能为空")
    @Schema(description = "SKU ID（mall_product_attr_value.id）")
    private Long id;

    @NotNull(message = "添加库存不能为空")
    @Min(value = 0, message = "添加库存不能小于0")
    @Schema(description = "添加库存")
    private Integer addStock;
}
