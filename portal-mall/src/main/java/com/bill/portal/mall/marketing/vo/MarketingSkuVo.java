package com.bill.portal.mall.marketing.vo;

import com.bill.portal.mall.product.vo.ProductSkuVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 营销活动 SKU 视图：主商品 SKU 字段 + 活动侧的价格 / 限量
 * <p>
 * 详情接口按 suk 把活动 SKU 合并回主商品规格：活动侧覆盖 price / quota / quotaShow / minPrice，
 * 未设置活动的规格回主商品值（活动字段为空、id 为空）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "营销活动SKU视图")
public class MarketingSkuVo extends ProductSkuVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "限量（活动侧，须不大于库存；未设置时为空）")
    private Integer quota;

    @Schema(description = "限量显示")
    private Integer quotaShow;

    @Schema(description = "砍价最低价（仅砍价活动）")
    private BigDecimal minPrice;
}
