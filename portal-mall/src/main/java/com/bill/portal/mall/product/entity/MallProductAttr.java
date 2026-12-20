package com.bill.portal.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品规格名
 */
@Data
@TableName(value = "mall_product_attr", autoResultMap = true)
@Schema(description = "商品属性（规格名）")
public class MallProductAttr extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "属性名（规格名）")
    private String attrName;

    @Schema(description = "属性值（规格值），英文逗号分隔")
    private String attrValues;

    @Schema(description = "是否展示规格图片")
    private Boolean isShowImage;

    @Schema(description = "租户ID")
    private Long tenantId;
}
