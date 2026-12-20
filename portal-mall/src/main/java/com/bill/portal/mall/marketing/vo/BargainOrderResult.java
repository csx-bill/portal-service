package com.bill.portal.mall.marketing.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 砍价下单选券/校验结果
 */
@Data
public class BargainOrderResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long recordId;

    private Long bargainId;

    private Long activitySkuId;

    private Long productId;

    private String title;

    private String image;

    private Long tempId;

    private BigDecimal price;
}