package com.bill.portal.mall.finance.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 佣金记录查询
 */
@Data
@Schema(description = "佣金记录查询")
public class BrokerageRecordQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "类型：1 订单返佣，2 申请提现，3 提现失败，4 提现成功，5 佣金转余额")
    private Integer type;

    @Schema(description = "用户搜索类型：all 全部，uid 用户ID，nickname 昵称，phone 手机号")
    private String searchType;

    @Schema(description = "用户搜索关键字")
    private String content;
}