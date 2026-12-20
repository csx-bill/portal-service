package com.bill.portal.mall.finance.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 提现审核
 */
@Data
@Schema(description = "提现审核")
public class WithdrawAuditReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请选择审核结果")
    @Min(value = -1, message = "审核结果有误")
    @Max(value = 1, message = "审核结果有误")
    @Schema(description = "审核结果：1 通过，-1 拒绝")
    private Integer status;

    @Size(max = 255, message = "拒绝原因不能超过 255 字")
    @Schema(description = "拒绝原因（拒绝时必填）")
    private String reason;
}