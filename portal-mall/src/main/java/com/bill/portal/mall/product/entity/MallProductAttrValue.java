package com.bill.portal.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.Jackson3TypeHandler;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.LinkedHashMap;

/**
 * 商品 SKU
 * <p>
 * suk 为规格值组合（attr_value|attr_value[|....]），attrValue 为属性名到属性值的对应关系
 */
@Data
@TableName(value = "mall_product_attr_value", autoResultMap = true)
@Schema(description = "商品属性值（SKU）")
public class MallProductAttrValue extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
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

    @Schema(description = "属性对应关系，如 {\"尺码\": \"2XL\", \"颜色\": \"白色\"}")
    @TableField(typeHandler = Jackson3TypeHandler.class)
    private LinkedHashMap<String, String> attrValue;

    @Schema(description = "并发版本控制")
    private Integer version;

    @Schema(description = "是否默认：false 否，true 是")
    private Boolean isDefault;

    @Schema(description = "是否显示")
    private Boolean isShow;

    @Schema(description = "租户ID")
    private Long tenantId;
}
