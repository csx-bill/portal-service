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
 * 售后单商品明细
 */
@Data
@TableName("mall_order_refund_item")
@Schema(description = "售后单商品明细")
public class MallOrderRefundItem extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long refundId;

    private Long orderInfoId;

    private Long productId;

    private Long skuId;

    private String productName;

    private String image;

    private String sku;

    private BigDecimal price;

    private Integer num;

    private BigDecimal amount;

    private Long tenantId;
}
