package com.bill.portal.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品规格值（可带规格图）
 */
@Data
@TableName(value = "mall_product_attr_option", autoResultMap = true)
@Schema(description = "商品规格属性（规格值）")
public class MallProductAttrOption extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品规格ID（mall_product_attr.id）")
    private Long attrId;

    @Schema(description = "属性值（规格值）")
    private String optionName;

    @Schema(description = "规格图片")
    private String image;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "租户ID")
    private Long tenantId;
}
