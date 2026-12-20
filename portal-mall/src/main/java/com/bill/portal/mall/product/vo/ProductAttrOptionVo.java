package com.bill.portal.mall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品规格值（详情里的 optionList 项，value 为规格值）
 */
@Data
@Schema(description = "商品规格值")
public class ProductAttrOptionVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "规格值")
    private String value;

    @Schema(description = "图片")
    private String image;

    @Schema(description = "排序")
    private Integer sort;
}
