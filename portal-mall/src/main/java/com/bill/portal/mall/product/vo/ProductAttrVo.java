package com.bill.portal.mall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 商品规格（详情接口带规格值列表）
 */
@Data
@Schema(description = "商品规格")
public class ProductAttrVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "属性名（规格名）")
    private String attrName;

    @Schema(description = "属性值（规格值），英文逗号分隔")
    private String attrValues;

    @Schema(description = "是否展示规格图片")
    private Boolean isShowImage;

    @Schema(description = "规格值列表")
    private List<ProductAttrOptionVo> optionList;
}
