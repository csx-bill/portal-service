package com.bill.portal.mall.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 订单状态文案（key 供前端判断操作，value 供展示）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单状态文案")
public class OrderStatusVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "状态标识：unPaid / notShipped / spike / bargain / complete / applyRefunding / refunding / refunded / deleted")
    private String key;

    @Schema(description = "状态文字")
    private String value;
}