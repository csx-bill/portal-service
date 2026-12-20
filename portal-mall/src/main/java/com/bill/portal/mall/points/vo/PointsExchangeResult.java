package com.bill.portal.mall.points.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 积分兑换下单校验结果
 */
@Data
public class PointsExchangeResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long goodsId;

    private Long productId;

    private Long skuId;

    private String productName;

    private String skuName;

    private String image;

    private Integer points;

    private BigDecimal cashPrice;

    private Integer num;

    private Integer pointsUsed;
}