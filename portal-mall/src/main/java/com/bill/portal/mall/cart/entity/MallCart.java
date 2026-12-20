package com.bill.portal.mall.cart.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 购物车（仅普通商品；活动商品走立即购买）
 * <p>
 * 有效性不落库，按商品上架状态与 SKU 库存实时计算（上架且有库存为有效）。
 */
@Data
@TableName(value = "mall_cart")
@Schema(description = "购物车")
public class MallCart extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "购物车ID")
    private Long id;

    @Schema(description = "用户ID（mall_user.id）")
    private Long userId;

    @Schema(description = "商品ID（mall_product.id）")
    private Long productId;

    @Schema(description = "商品SKU ID（mall_product_attr_value.id）")
    private Long skuId;

    @Schema(description = "商品数量")
    private Integer cartNum;

    @Schema(description = "租户ID")
    private Long tenantId;
}