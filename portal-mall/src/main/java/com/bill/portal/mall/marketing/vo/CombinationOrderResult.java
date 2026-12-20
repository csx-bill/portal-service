package com.bill.portal.mall.marketing.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 拼团下单选券/校验结果
 */
@Data
public class CombinationOrderResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long combinationId;

    private Long teamId;

    private Long activitySkuId;

    private Long productId;

    private String title;

    private String image;

    private Long tempId;

    private BigDecimal price;
}