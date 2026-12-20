package com.bill.portal.mall.order.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单发货
 */
@Data
@Schema(description = "订单发货")
public class OrderSendReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请选择发货类型")
    @Schema(description = "发货类型：express 快递，send 送货，fictitious 虚拟")
    private String deliveryType;

    @Size(max = 64, message = "快递公司 / 送货人姓名过长")
    @Schema(description = "快递公司名称 / 送货人姓名")
    private String deliveryName;

    @Size(max = 64, message = "快递单号 / 送货人电话过长")
    @Schema(description = "快递单号 / 送货人电话")
    private String deliveryId;

    @Size(max = 32, message = "快递公司编码过长")
    @Schema(description = "快递公司编码（快递发货时传）")
    private String deliveryCode;
}
