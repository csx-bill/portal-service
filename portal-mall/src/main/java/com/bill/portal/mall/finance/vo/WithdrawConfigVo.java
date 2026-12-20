package com.bill.portal.mall.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 用户提现配置
 */
@Data
@Schema(description = "用户提现配置")
public class WithdrawConfigVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "分销是否开启")
    private Boolean brokerageFuncStatus;

    @Schema(description = "可提现佣金")
    private BigDecimal brokeragePrice;

    @Schema(description = "最低提现金额")
    private BigDecimal minExtractPrice;

    @Schema(description = "可提现银行（多行文本）")
    private String extractBank;
}