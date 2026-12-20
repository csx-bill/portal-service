package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 小程序拼团活动商品
 */
@Data
@Schema(description = "小程序拼团活动商品")
public class AppCombinationVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long productId;

    private String title;

    private String image;

    private BigDecimal price;

    private BigDecimal otPrice;

    private Integer people;

    private Integer sales;

    private Integer stock;

    private Integer quota;

    private Integer quotaShow;

    private Integer progress;

    private String state;

    private LocalDateTime startTime;

    private LocalDateTime stopTime;

    private Integer effectiveTime;

    private Integer onceNum;

    private Boolean specType;
}