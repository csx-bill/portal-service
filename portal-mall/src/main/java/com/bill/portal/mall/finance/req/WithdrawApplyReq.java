package com.bill.portal.mall.finance.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 用户申请提现
 */
@Data
@Schema(description = "用户申请提现")
public class WithdrawApplyReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请选择提现方式")
    @Schema(description = "提现方式：bank 银行卡，alipay 支付宝，weixin 微信")
    private String extractType;

    @NotNull(message = "请填写提现金额")
    @DecimalMin(value = "0.01", message = "提现金额不能小于 0.01 元")
    @Digits(integer = 10, fraction = 2, message = "提现金额最多两位小数")
    @Schema(description = "提现金额")
    private BigDecimal extractPrice;

    @Size(max = 32, message = "姓名过长")
    @Schema(description = "提现人姓名")
    private String realName;

    @Size(max = 64, message = "银行卡号过长")
    @Schema(description = "银行卡号")
    private String bankCode;

    @Size(max = 128, message = "开户行过长")
    @Schema(description = "开户行")
    private String bankName;

    @Size(max = 255, message = "开户行地址过长")
    @Schema(description = "开户行地址")
    private String bankAddress;

    @Size(max = 64, message = "支付宝账号过长")
    @Schema(description = "支付宝账号")
    private String alipayCode;

    @Size(max = 64, message = "微信号过长")
    @Schema(description = "微信号")
    private String wechat;

    @Size(max = 255, message = "收款码地址过长")
    @Schema(description = "收款码图片")
    private String qrcodeUrl;

    @Size(max = 255, message = "备注不能超过 255 字")
    @Schema(description = "备注")
    private String mark;
}