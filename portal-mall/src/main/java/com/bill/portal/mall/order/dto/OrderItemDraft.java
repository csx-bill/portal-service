package com.bill.portal.mall.order.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 结算中的商品行快照（预下单校验、运费计算、下单落库共用）
 */
@Data
public class OrderItemDraft {

    private Long productId;

    private Long skuId;

    private String productName;

    private String image;

    private String sku;

    private BigDecimal price;

    private Integer payNum;

    private BigDecimal weight;

    private BigDecimal volume;

    /** 商品运费模板 ID */
    private Long tempId;

    /** 商品分类 ID（优惠券品类匹配） */
    private String cateId;

    /** SKU 版本号（下单扣库存乐观锁） */
    private Integer skuVersion;

    /** 秒杀活动 ID（普通订单为空） */
    private Long seckillId;

    /** 秒杀活动 SKU ID（普通订单为空） */
    private Long seckillSkuId;

    /** 砍价活动 ID */
    private Long bargainId;

    /** 砍价发起记录 ID */
    private Long bargainUserId;

    /** 砍价活动 SKU ID */
    private Long bargainSkuId;

    /** 拼团活动 ID */
    private Long combinationId;

    /** 拼团活动 SKU ID */
    private Long combinationSkuId;

    /** 拼团团 ID */
    private Long teamId;

    /** 积分兑换商品 ID */
    private Long pointsGoodsId;

    /** 本行消耗积分 */
    private Integer pointsUsed;
}
