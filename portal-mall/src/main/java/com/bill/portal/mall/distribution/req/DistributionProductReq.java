package com.bill.portal.mall.distribution.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 商品返佣配置保存（分销域自建表，商品域不受影响）
 */
@Data
@Schema(description = "商品返佣配置保存")
public class DistributionProductReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请选择是否单独分佣")
    @Schema(description = "是否单独分佣：true 用 SKU 固定金额，false 用全局比例")
    private Boolean isSub;

    @Schema(description = "SKU 固定返佣（isSub 为 false 时可不传，传空则清空已有金额）")
    private List<DistributionSkuReq> skus;

    /**
     * 单条 SKU 的固定返佣金额
     */
    @Data
    @Schema(description = "SKU 固定返佣")
    public static class DistributionSkuReq implements Serializable {

        private static final long serialVersionUID = 1L;

        @NotNull(message = "SKU ID 不能为空")
        @Schema(description = "商品SKU ID（mall_product_attr_value.id）")
        private Long skuId;

        @Schema(description = "规格值组合")
        private String suk;

        @NotNull(message = "请填写一级返佣金额")
        @DecimalMin(value = "0", message = "一级返佣金额不能小于0")
        @Schema(description = "一级返佣金额（元）")
        private BigDecimal brokerage;

        @NotNull(message = "请填写二级返佣金额")
        @DecimalMin(value = "0", message = "二级返佣金额不能小于0")
        @Schema(description = "二级返佣金额（元）")
        private BigDecimal brokerageTwo;
    }
}
