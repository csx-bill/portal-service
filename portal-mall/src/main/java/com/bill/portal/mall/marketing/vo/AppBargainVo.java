package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 小程序砍价活动商品
 */
@Data
@Schema(description = "小程序砍价活动商品")
public class AppBargainVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long productId;

    private String title;

    private String image;

    private String storeName;

    private BigDecimal price;

    private BigDecimal minPrice;

    private Integer stock;

    private Integer sales;

    private Integer quota;

    private Integer quotaShow;

    private Integer peopleNum;

    private Integer num;

    private Integer bargainNum;

    private String state;

    private LocalDateTime startTime;

    private LocalDateTime stopTime;
}