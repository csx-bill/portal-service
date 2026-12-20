package com.bill.portal.mall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 运费模板区域费用分组
 */
@Data
@Schema(description = "运费模板区域费用分组")
public class FreightRegionGroupVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "城市名称描述，多个英文逗号拼接")
    private String title;

    @Schema(description = "首件")
    private BigDecimal first;

    @Schema(description = "首件运费")
    private BigDecimal firstPrice;

    @Schema(description = "续件")
    private BigDecimal renewal;

    @Schema(description = "续件运费")
    private BigDecimal renewalPrice;
}
