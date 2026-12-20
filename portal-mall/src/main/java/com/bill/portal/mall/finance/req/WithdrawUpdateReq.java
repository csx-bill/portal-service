package com.bill.portal.mall.finance.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 修改提现收款信息（不允许修改提现金额）
 */
@Data
@Schema(description = "修改提现收款信息")
public class WithdrawUpdateReq implements Serializable {

    private static final long serialVersionUID = 1L;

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