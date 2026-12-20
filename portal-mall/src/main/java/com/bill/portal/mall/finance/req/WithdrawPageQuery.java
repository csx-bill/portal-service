package com.bill.portal.mall.finance.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 提现记录查询
 */
@Data
@Schema(description = "提现记录查询")
public class WithdrawPageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户搜索类型：all 全部，uid 用户ID，nickname 昵称，phone 手机号")
    private String searchType;

    @Schema(description = "用户搜索关键字")
    private String content;

    @Schema(description = "提现状态：-1 已拒绝，0 审核中，1 已提现")
    private Integer status;

    @Schema(description = "提现方式：bank / alipay / weixin")
    private String extractType;

    @Schema(description = "创建时间区间，格式 yyyy-MM-dd,yyyy-MM-dd")
    private String dateLimit;

    @Schema(description = "关键字：微信号 / 姓名 / 支付宝账号 / 银行卡号 / 失败原因")
    private String keywords;
}