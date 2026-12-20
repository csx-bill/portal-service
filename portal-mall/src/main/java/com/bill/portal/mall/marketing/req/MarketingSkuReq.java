package com.bill.portal.mall.marketing.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 营销活动 SKU 请求（秒杀 / 砍价 / 拼团共用）
 * <p>
 * stock 取自主商品；quota 为活动限量（不传按库存计），须不大于库存；minPrice 仅砍价使用。
 */
@Data
@Schema(description = "营销活动SKU")
public class MarketingSkuReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "规格值组合不能为空")
    @Schema(description = "规格值组合，如 2XL|白色")
    private String suk;

    @Schema(description = "库存（取自主商品）")
    private Integer stock;

    @NotNull(message = "请填写活动价格")
    @DecimalMin(value = "0", message = "活动价格不能小于0")
    @Schema(description = "活动价格")
    private BigDecimal price;

    @Schema(description = "规格图")
    private String image;

    @Schema(description = "成本价")
    private BigDecimal cost;

    @Schema(description = "商品编号")
    private String barCode;

    @Schema(description = "原价")
    private BigDecimal otPrice;

    @Schema(description = "重量")
    private BigDecimal weight;

    @Schema(description = "体积")
    private BigDecimal volume;

    @Schema(description = "属性对应关系，如 { 尺码: 2XL, 颜色: 白色 }")
    private Map<String, String> attrValue;

    @Min(value = 1, message = "限量必须大于0")
    @Schema(description = "限量（不传按库存计）")
    private Integer quota;

    @Schema(description = "限量显示")
    private Integer quotaShow;

    @Schema(description = "砍价最低价（仅砍价使用）")
    private BigDecimal minPrice;

    @Schema(description = "是否默认规格")
    private Boolean isDefault;

    @Schema(description = "是否显示")
    private Boolean isShow;
}
