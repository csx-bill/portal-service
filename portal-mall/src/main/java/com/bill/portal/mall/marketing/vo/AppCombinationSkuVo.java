package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 小程序拼团活动 SKU
 */
@Data
@Schema(description = "小程序拼团活动SKU")
public class AppCombinationSkuVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String suk;

    private BigDecimal price;

    private Integer stock;

    private Integer quota;

    private Integer quotaShow;

    private Integer sales;

    private String image;

    private Map<String, String> attrValue;

    private Boolean isDefault;

    private Boolean isShow;
}