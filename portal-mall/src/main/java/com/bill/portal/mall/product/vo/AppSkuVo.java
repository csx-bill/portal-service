package com.bill.portal.mall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 小程序商品 SKU（不含成本、条码等管理端字段）
 */
@Data
@Schema(description = "小程序商品SKU")
public class AppSkuVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String suk;

    private Integer stock;

    private BigDecimal price;

    private String image;

    private BigDecimal otPrice;

    @Schema(description = "属性名到属性值的映射")
    private Map<String, String> attrValue;

    private Boolean isDefault;

    @Schema(description = "会员价；未登录或无折扣时为空")
    private BigDecimal memberPrice;
}