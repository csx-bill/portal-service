package com.bill.portal.mall.finance.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 资金监控查询
 */
@Data
@Schema(description = "资金监控查询")
public class FinanceMonitorQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户搜索类型：all 全部，uid 用户ID，nickname 昵称，phone 手机号")
    private String searchType;

    @Schema(description = "用户搜索关键字")
    private String content;

    @Schema(description = "创建时间区间，格式 yyyy-MM-dd,yyyy-MM-dd")
    private String dateLimit;

    @Schema(description = "明细类型：recharge / admin / productRefund / payProduct / transferIn")
    private String title;
}