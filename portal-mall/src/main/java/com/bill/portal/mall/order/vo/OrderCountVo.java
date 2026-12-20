package com.bill.portal.mall.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单各页签数量
 */
@Data
@Schema(description = "订单各页签数量")
public class OrderCountVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer all;

    private Integer unPaid;

    private Integer notShipped;

    private Integer spike;

    private Integer bargain;

    private Integer complete;

    private Integer refunding;

    private Integer refunded;

    private Integer deleted;
}