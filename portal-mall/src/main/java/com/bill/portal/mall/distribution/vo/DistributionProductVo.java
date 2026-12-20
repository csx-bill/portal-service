package com.bill.portal.mall.distribution.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 商品返佣配置视图（供商品编辑页的分销页签使用）
 * <p>
 * funcStatus 为分销总开关（false 时商品编辑页隐藏分销页签）；
 * skus 已与商品当前规格合并（按 skuId），未保存过的 SKU 金额为 0。
 */
@Data
@Schema(description = "商品返佣配置")
public class DistributionProductVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "分销启用（读自分销设置）")
    private Boolean funcStatus;

    @Schema(description = "是否单独分佣")
    private Boolean isSub;

    @Schema(description = "SKU 固定返佣（已合并当前商品规格）")
    private List<DistributionSkuVo> skus;

    /**
     * 单条 SKU 的固定返佣
     */
    @Data
    @Schema(description = "SKU 固定返佣")
    public static class DistributionSkuVo implements Serializable {

        private static final long serialVersionUID = 1L;

        @Schema(description = "商品SKU ID（mall_product_attr_value.id）")
        private Long skuId;

        @Schema(description = "规格值组合")
        private String suk;

        @Schema(description = "一级返佣金额（元），未保存过为 0")
        private BigDecimal brokerage;

        @Schema(description = "二级返佣金额（元），未保存过为 0")
        private BigDecimal brokerageTwo;
    }
}
