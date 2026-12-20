package com.bill.portal.mall.finance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现申请
 * <p>
 * extractType：bank 银行卡、alipay 支付宝、weixin 微信；
 * status：-1 已拒绝、0 审核中、1 已提现；审核通过仅改状态，不做外部打款。
 */
@Data
@TableName(value = "mall_user_extract")
@Schema(description = "提现申请")
public class MallUserExtract extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "提现ID")
    private Long id;

    @Schema(description = "用户ID（mall_user.id）")
    private Long userId;

    @Schema(description = "提现人姓名")
    private String realName;

    @Schema(description = "提现方式：bank 银行卡，alipay 支付宝，weixin 微信")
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

    @Schema(description = "申请后的佣金余额")
    private BigDecimal balance;

    @Schema(description = "备注")
    private String mark;

    @Schema(description = "拒绝原因")
    private String failMsg;

    @Schema(description = "拒绝时间")
    private LocalDateTime failTime;

    @Schema(description = "状态：-1 已拒绝，0 审核中，1 已提现")
    private Integer status;

    @Schema(description = "租户ID")
    private Long tenantId;
}