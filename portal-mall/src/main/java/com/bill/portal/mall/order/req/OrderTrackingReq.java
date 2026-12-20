package com.bill.portal.mall.order.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 修改运单号 / 送货信息
 */
@Data
@Schema(description = "修改运单号")
public class OrderTrackingReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Size(max = 64, message = "快递公司 / 送货人姓名过长")
    @Schema(description = "快递公司名称 / 送货人姓名")
    private String deliveryName;

    @Size(max = 64, message = "快递单号 / 送货人电话过长")
    @Schema(description = "快递单号 / 送货人电话")
    private String deliveryId;

    @Size(max = 32, message = "快递公司编码过长")
    @Schema(description = "快递公司编码")
    private String deliveryCode;
}
