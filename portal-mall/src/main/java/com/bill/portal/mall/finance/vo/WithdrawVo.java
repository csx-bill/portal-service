package com.bill.portal.mall.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现记录行
 */
@Data
@Schema(description = "提现记录行")
public class WithdrawVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "提现ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String nickName;

    @Schema(description = "提现人姓名")
    private String realName;

    @Schema(description = "提现方式")
    private String extractType;

    @Schema(description = "银行卡号")
    private String bankCode;

    @Schema(description = "开户行")
    private String bankName;

    @Schema(description = "开户行地址")
    private String bankAddress;

    @Schema(description = "支付宝账号")
    private String alipayCode;

    @Schema(description = "微信号")
    private String wechat;

    @Schema(description = "收款码图片")
    private String qrcodeUrl;

    @Schema(description = "提现金额")
    private BigDecimal extractPrice;

    @Schema(description = "申请后佣金余额")
    private BigDecimal balance;

    @Schema(description = "备注")
    private String mark;

    @Schema(description = "拒绝原因")
    private String failMsg;

    @Schema(description = "状态：-1 已拒绝，0 审核中，1 已提现")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}