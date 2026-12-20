package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 活动详情的规格部分（秒杀 / 砍价 / 拼团共用）
 * <p>
 * attr / attrValue 已按 suk 与主商品规格合并：活动侧覆盖价格与限量，未设置的规格回主商品值。
 */
@Data
@Schema(description = "活动规格（合并主商品）")
public class MarketingSpecVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品ID（mall_product.id）")
    private Long productId;

    @Schema(description = "规格类型：false 单规格，true 多规格（取自主商品）")
    private Boolean specType;

    @Schema(description = "规格名列表（无活动规格时回主商品规格名）")
    private List<com.bill.portal.mall.product.vo.ProductAttrVo> attr;

    @Schema(description = "SKU 列表（合并后的规格值）")
    private List<MarketingSkuVo> attrValue;
}
