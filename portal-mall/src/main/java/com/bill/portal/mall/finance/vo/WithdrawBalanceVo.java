package com.bill.portal.mall.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 提现统计
 */
@Data
@Schema(description = "提现统计")
public class WithdrawBalanceVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "已提现金额")
    private BigDecimal withdrawn;

    @Schema(description = "未提现金额（区间佣金收入 - 已完成扣减）")
    private BigDecimal unDrawn;

    @Schema(description = "佣金总金额（已完成订单返佣）")
    private BigDecimal commissionTotal;

    @Schema(description = "待提现金额（审核中）")
    private BigDecimal toBeWithdrawn;
}