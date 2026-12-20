package com.bill.portal.mall.product.req;

import com.bill.portal.mall.product.dto.ProductStockItem;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 商品快捷添加库存请求
 */
@Data
@Schema(description = "商品快捷添加库存请求")
public class ProductStockReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "商品ID不能为空")
    @Schema(description = "商品ID")
    private Long id;

    @Valid
    @NotEmpty(message = "商品规格属性列表不能为空")
    @Schema(description = "商品规格属性列表")
    private List<ProductStockItem> attrValueList;
}
