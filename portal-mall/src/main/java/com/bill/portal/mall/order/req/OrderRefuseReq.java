package com.bill.portal.mall.order.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 拒绝退款
 */
@Data
@Schema(description = "拒绝退款")
public class OrderRefuseReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请填写拒绝退款原因")
    @Size(max = 255, message = "原因不能超过 255 字")
    @Schema(description = "拒绝退款原因")
    private String reason;
}