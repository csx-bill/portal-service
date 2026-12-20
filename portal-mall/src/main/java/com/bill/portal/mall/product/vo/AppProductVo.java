package com.bill.portal.mall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 小程序商品卡片
 */
@Data
@Schema(description = "小程序商品卡片")
public class AppProductVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String image;

    private String storeName;

    private BigDecimal price;

    private BigDecimal otPrice;

    private Integer sales;

    private Integer stock;

    private String unitName;

    @Schema(description = "会员折扣（100 表示无折扣）")
    private Integer memberDiscount;

    @Schema(description = "会员价；未登录或无折扣时为空")
    private BigDecimal memberPrice;
}