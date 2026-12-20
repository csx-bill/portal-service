package com.bill.portal.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品规格模板（建商品时套用）
 */
@Data
@TableName(value = "mall_product_rule", autoResultMap = true)
@Schema(description = "商品规则值(规格)模板")
public class MallProductRule extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "规格名称")
    private String ruleName;

    @Schema(description = "规格值（JSON：[{\"detail\": [\"string\"], \"title\": \"string\"}]）")
    private String ruleValue;

    @Schema(description = "租户ID")
    private Long tenantId;
}
