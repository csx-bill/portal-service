package com.bill.portal.mall.order.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 商家备注
 */
@Data
@Schema(description = "商家备注")
public class OrderMarkReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Size(max = 255, message = "备注不能超过 255 字")
    @Schema(description = "商家备注")
    private String remark;
}