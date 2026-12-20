package com.bill.portal.mall.order.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 买家填写退货物流
 */
@Data
@Schema(description = "买家填写退货物流")
public class OrderReturnReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请填写退货物流公司")
    @Size(max = 64, message = "物流公司不能超过64字")
    @Schema(description = "退货物流公司 / 送货人")
    private String deliveryName;

    @NotBlank(message = "请填写退货物流单号")
    @Size(max = 64, message = "物流单号不能超过64字")
    @Schema(description = "退货物流单号 / 送货人电话")
    private String deliveryId;
}
