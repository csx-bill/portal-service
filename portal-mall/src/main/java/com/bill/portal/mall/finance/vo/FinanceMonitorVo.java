package com.bill.portal.mall.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 资金监控行
 */
@Data
@Schema(description = "资金监控行")
public class FinanceMonitorVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "账单ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "收支方向：0 支出，1 获得")
    private Integer pm;

    @Schema(description = "变动金额")
    private BigDecimal number;

    @Schema(description = "明细类型")
    private String title;

    @Schema(description = "备注")
    private String mark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}