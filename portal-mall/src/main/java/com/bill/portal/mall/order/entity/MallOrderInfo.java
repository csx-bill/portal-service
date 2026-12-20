package com.bill.portal.mall.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单商品明细（下单时的商品快照）
 */
@Data
@TableName(value = "mall_order_info")
@Schema(description = "订单商品明细")
public class MallOrderInfo extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "订单ID（mall_order.id）")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品SKU ID（mall_product_attr_value.id）")
    private Long skuId;

    @Schema(description = "商品名称（快照）")
    private String productName;

    @Schema(description = "商品图片（快照）")
    private String image;

    @Schema(description = "规格值组合（快照）")
    private String sku;

    @Schema(description = "成交单价（快照）")
    private BigDecimal price;

    @Schema(description = "购买数量")
    private Integer payNum;

    @Schema(description = "重量（快照）")
    private BigDecimal weight;

    @Schema(description = "体积（快照）")
    private BigDecimal volume;

    @Schema(description = "租户ID")
    private Long tenantId;
}
