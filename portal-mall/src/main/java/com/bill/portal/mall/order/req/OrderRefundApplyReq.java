package com.bill.portal.mall.order.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 用户申请退款
 */
@Data
@Schema(description = "用户申请退款")
public class OrderRefundApplyReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "退款类型：1 仅退款，2 退货退款")
    @Min(value = 1, message = "退款类型不正确")
    @Max(value = 2, message = "退款类型不正确")
    private Integer refundType;

    @DecimalMin(value = "0.01", message = "退款金额必须大于0")
    @Schema(description = "申请退款金额，为空按实付金额")
    private BigDecimal refundAmount;

    @NotBlank(message = "请填写退款原因")
    @Size(max = 255, message = "退款原因不能超过 255 字")
    @Schema(description = "退款原因")
    private String refundReasonWap;

    @Size(max = 255, message = "说明不能超过 255 字")
    @Schema(description = "退款说明")
    private String refundReasonWapExplain;

    @Size(max = 1000, message = "凭证图片过多")
    @Schema(description = "退款凭证图片，多个英文逗号分隔")
    private String refundReasonWapImg;

    @Schema(description = "退款商品明细（按订单项 / 数量部分退款）；为空表示整单退款")
    private java.util.List<com.bill.portal.mall.order.dto.OrderRefundItem> items;
}
