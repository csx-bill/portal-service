package com.bill.portal.mall.marketing.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 满减阶梯规则：满 threshold 减 discount
 */
@Data
@Schema(description = "满减阶梯规则")
public class FullReductionRule implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "门槛金额")
    private BigDecimal threshold;

    @Schema(description = "减免金额")
    private BigDecimal discount;
}
