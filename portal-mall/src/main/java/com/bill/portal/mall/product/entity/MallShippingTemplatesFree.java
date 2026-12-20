package com.bill.portal.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 运费模板包邮规则
 * <p>
 * 每行对应一个城市，满足满 number 件（或 kg）且满 price 元时包邮；同一 uniqid 的行属于同一组
 */
@Data
@TableName(value = "mall_shipping_templates_free", autoResultMap = true)
@Schema(description = "运费模板包邮规则")
public class MallShippingTemplatesFree extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "模板ID")
    private Long tempId;

    @Schema(description = "城市ID（mall_region.city_id），0 表示全国")
    private Integer cityId;

    @Schema(description = "描述")
    private String title;

    @Schema(description = "包邮件数")
    private BigDecimal number;

    @Schema(description = "包邮金额")
    private BigDecimal price;

    @Schema(description = "分组唯一值")
    private String uniqid;

    @Schema(description = "租户ID")
    private Long tenantId;
}
