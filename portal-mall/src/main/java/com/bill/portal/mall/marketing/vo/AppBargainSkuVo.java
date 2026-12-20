package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 小程序砍价活动 SKU（砍价为单规格）
 */
@Data
@Schema(description = "小程序砍价活动SKU")
public class AppBargainSkuVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String suk;

    private BigDecimal price;

    private Integer stock;

    private Integer quota;

    private String image;

    private Boolean isDefault;

    private Boolean isShow;
}