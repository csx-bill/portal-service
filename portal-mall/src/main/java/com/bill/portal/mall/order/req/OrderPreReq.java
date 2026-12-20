package com.bill.portal.mall.order.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 预下单请求：购物车勾选 或 立即购买
 */
@Data
@Schema(description = "预下单请求")
public class OrderPreReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "下单来源：cart 购物车，buyNow 立即购买，seckill 秒杀")
    private String type;

    @Schema(description = "购物车行 ID（type=cart）")
    private List<Long> cartIds;

    @Schema(description = "商品 ID（type=buyNow）")
    private Long productId;

    @Schema(description = "SKU ID（type=buyNow）")
    private Long skuId;

    @Schema(description = "购买数量（type=buyNow / seckill）")
    private Integer num;

    @Schema(description = "秒杀活动 ID（type=seckill）")
    private Long seckillId;

    @Schema(description = "秒杀活动 SKU ID（type=seckill）")
    private Long seckillSkuId;

    @Schema(description = "砍价活动 ID（type=bargain）")
    private Long bargainId;

    @Schema(description = "砍价发起记录 ID（type=bargain）")
    private Long bargainUserId;

    @Schema(description = "拼团活动 ID（type=combination）")
    private Long combinationId;

    @Schema(description = "拼团活动 SKU ID（type=combination）")
    private Long combinationSkuId;

    @Schema(description = "拼团团 ID（type=combination）")
    private Long teamId;

    @Schema(description = "积分兑换商品 ID（type=points）")
    private Long pointsGoodsId;
}
