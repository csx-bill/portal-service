package com.bill.portal.mall.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 运费模板区域费用项
 */
@Data
@Schema(description = "运费模板区域费用项")
public class FreightRegionItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请选择城市")
    @Schema(description = "城市ID（只要最后一级城市ID），多个逗号分割。全国传 all 或 0")
    private String cityId;

    @Schema(description = "城市名称描述（JSON 数组字符串，每项为 [省, 市, 区, cityId] 的 JSON 字符串）")
    private String title;

    @DecimalMin(value = "0.1", message = "首件金额不能低于0.1")
    @Schema(description = "首件")
    private BigDecimal first;

    @DecimalMin(value = "0.1", message = "首件运费金额不能低于0.1")
    @Schema(description = "首件运费")
    private BigDecimal firstPrice;

    @DecimalMin(value = "0.1", message = "续件不能低于0.1")
    @Schema(description = "续件")
    private BigDecimal renewal;

    @DecimalMin(value = "0.1", message = "续件运费金额不能低于0.1")
    @Schema(description = "续件运费")
    private BigDecimal renewalPrice;
}
