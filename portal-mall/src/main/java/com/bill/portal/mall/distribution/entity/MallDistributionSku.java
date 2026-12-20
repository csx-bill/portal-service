package com.bill.portal.mall.distribution.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品 SKU 的固定返佣金额（is_sub 为 true 时使用，单位元）
 * <p>
 * sku_id 为商品域的规格值 ID（商品域保证规格组合未变的 SKU 原地更新、ID 稳定）；
 * 保存时整体删旧插新。
 */
@Data
@TableName(value = "mall_distribution_sku")
@Schema(description = "商品SKU固定返佣")
public class MallDistributionSku extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "商品ID（mall_product.id）")
    private Long productId;

    @Schema(description = "商品SKU ID（mall_product_attr_value.id）")
    private Long skuId;

    @Schema(description = "规格值组合，如 2XL|白色")
    private String suk;

    @Schema(description = "一级返佣金额（元）")
    private BigDecimal brokerage;

    @Schema(description = "二级返佣金额（元）")
    private BigDecimal brokerageTwo;

    @Schema(description = "租户ID")
    private Long tenantId;
}
