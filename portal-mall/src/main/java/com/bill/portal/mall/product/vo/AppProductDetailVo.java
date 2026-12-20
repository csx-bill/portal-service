package com.bill.portal.mall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 小程序商品详情
 */
@Data
@Schema(description = "小程序商品详情")
public class AppProductDetailVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String image;

    private List<String> sliderImage;

    private String storeName;

    private BigDecimal price;

    private BigDecimal otPrice;

    private String unitName;

    private Integer sales;

    private Integer stock;

    private Boolean specType;

    private List<ProductAttrVo> attr;

    private List<AppSkuVo> skus;

    private String content;

    private List<ProductGuaranteeVo> guaranteeList;

    @Schema(description = "会员折扣（100 表示无折扣）")
    private Integer memberDiscount;

    @Schema(description = "会员价；未登录或无折扣时为空")
    private BigDecimal memberPrice;
}