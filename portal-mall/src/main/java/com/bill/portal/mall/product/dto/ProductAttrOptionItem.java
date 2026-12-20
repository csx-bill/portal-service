package com.bill.portal.mall.product.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品规格值项
 */
@Data
@Schema(description = "商品规格值项")
public class ProductAttrOptionItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "属性名不能为空")
    @Size(max = 30, message = "属性名长度不能超过30个字符")
    @JsonProperty("value")
    @Schema(description = "属性值（规格值）")
    private String optionName;

    @Schema(description = "图片")
    private String image;

    @Schema(description = "排序")
    private Integer sort;
}
