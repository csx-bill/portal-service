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
 * 运费模板指定区域费用
 * <p>
 * 每行对应一个城市，cityId=0 表示全国；同一 uniqid 的行属于同一组（同首件/续件/费用）
 */
@Data
@TableName(value = "mall_shipping_templates_region", autoResultMap = true)
@Schema(description = "运费模板指定区域费用")
public class MallShippingTemplatesRegion extends BaseEntity implements Serializable {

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

    @Schema(description = "首件")
    private BigDecimal first;

    @Schema(description = "首件运费")
    private BigDecimal firstPrice;

    @Schema(description = "续件")
    private BigDecimal renewal;

    @Schema(description = "续件运费")
    private BigDecimal renewalPrice;

    @Schema(description = "分组唯一值")
    private String uniqid;

    @Schema(description = "租户ID")
    private Long tenantId;
}
