package com.bill.portal.mall.order.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 预下单缓存中的商品行（只存引用与数量，展示与结算时实时读取商品数据）
 */
@Data
public class PreOrderLine implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long productId;

    private Long skuId;

    private Integer payNum;

    /** 秒杀活动 ID（type=seckill） */
    private Long seckillId;

    /** 秒杀活动 SKU ID（type=seckill） */
    private Long seckillSkuId;

    /** 砍价活动 ID（type=bargain） */
    private Long bargainId;

    /** 砍价发起记录 ID（type=bargain） */
    private Long bargainUserId;

    /** 砍价活动 SKU ID（type=bargain） */
    private Long bargainSkuId;

    /** 拼团活动 ID（type=combination） */
    private Long combinationId;

    /** 拼团活动 SKU ID（type=combination） */
    private Long combinationSkuId;

    /** 拼团团 ID（type=combination） */
    private Long teamId;

    /** 积分兑换商品 ID（type=points） */
    private Long pointsGoodsId;
}
