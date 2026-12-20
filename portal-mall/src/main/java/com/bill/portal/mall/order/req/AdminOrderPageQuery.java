package com.bill.portal.mall.order.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 管理端订单列表查询
 */
@Data
@Schema(description = "管理端订单列表查询")
public class AdminOrderPageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "页签：all / unPaid / notShipped / spike / bargain / complete / refunding / refunded / deleted")
    private String status;

    @Schema(description = "订单号，模糊匹配")
    private String orderNo;

    @Schema(description = "物流单号，模糊匹配")
    private String deliveryId;

    @Schema(description = "用户搜索类型：all 全部，uid 用户ID，nickname 昵称，phone 手机号")
    private String searchType;

    @Schema(description = "用户搜索关键字")
    private String content;

    @Schema(description = "创建时间区间，格式 yyyy-MM-dd,yyyy-MM-dd")
    private String dateLimit;
}
