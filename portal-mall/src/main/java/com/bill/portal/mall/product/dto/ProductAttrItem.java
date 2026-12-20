package com.bill.portal.mall.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 商品属性（规格）项
 */
@Data
@Schema(description = "商品属性（规格）项")
public class ProductAttrItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "规格名不能为空")
    @Schema(description = "属性名（规格名）")
    private String attrName;

    @Schema(description = "属性值（规格值），英文逗号分隔")
    private String attrValues;

    @NotNull(message = "请选择是否展示规格图片")
    @Schema(description = "是否展示规格图片")
    private Boolean isShowImage;

    @Valid
    @Schema(description = "规格属性数组")
    private List<ProductAttrOptionItem> optionList;
}
