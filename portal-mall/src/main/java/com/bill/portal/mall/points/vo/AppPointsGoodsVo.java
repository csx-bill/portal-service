package com.bill.portal.mall.points.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 小程序积分兑换商品
 */
@Data
public class AppPointsGoodsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long productId;

    private Long skuId;

    private String productName;

    private String skuName;

    private String image;

    private Integer points;

    private BigDecimal cashPrice;

    private Integer stock;

    private Integer sold;

    private Integer limitPerUser;

    private LocalDateTime startTime;

    private LocalDateTime endTime;
}