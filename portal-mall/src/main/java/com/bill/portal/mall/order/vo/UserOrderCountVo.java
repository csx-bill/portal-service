package com.bill.portal.mall.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 小程序订单状态数量
 */
@Data
@Schema(description = "小程序订单状态数量")
public class UserOrderCountVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "待付款")
    private Integer unpaid;

    @Schema(description = "待发货")
    private Integer notShipped;

    @Schema(description = "待收货")
    private Integer spike;

    @Schema(description = "待评价")
    private Integer bargain;

    @Schema(description = "退款中")
    private Integer refunding;

    @Schema(description = "已退款")
    private Integer refunded;
}