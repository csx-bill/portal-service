package com.bill.portal.mall.distribution.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品单独分佣开关（分销域自建表按商品 ID 关联，商品域不携带分销字段）
 */
@Data
@TableName(value = "mall_distribution_product")
@Schema(description = "商品单独分佣开关")
public class MallDistributionProduct extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "商品ID（mall_product.id）")
    private Long productId;

    @Schema(description = "是否单独分佣：true 用 SKU 固定金额，false 用全局比例")
    private Boolean isSub;

    @Schema(description = "租户ID")
    private Long tenantId;
}
