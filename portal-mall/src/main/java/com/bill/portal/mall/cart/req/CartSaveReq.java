package com.bill.portal.mall.cart.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 加入购物车（普通商品）
 */
@Data
@Schema(description = "加入购物车")
public class CartSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请选择商品")
    @Schema(description = "商品ID")
    private Long productId;

    @NotNull(message = "请选择商品规格")
    @Schema(description = "商品SKU ID（mall_product_attr_value.id）")
    private Long skuId;

    @NotNull(message = "请填写购买数量")
    @Min(value = 1, message = "购买数量最少为1")
    @Max(value = 99, message = "购买数量最多为99")
    @Schema(description = "购买数量（1-99）")
    private Integer cartNum;
}
