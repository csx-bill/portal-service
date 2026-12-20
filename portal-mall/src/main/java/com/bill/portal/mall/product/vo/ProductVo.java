package com.bill.portal.mall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品列表行（附分类名）
 */
@Data
@Schema(description = "商品列表行")
public class ProductVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品ID")
    private Long id;

    @Schema(description = "商品图片")
    private String image;

    @Schema(description = "商品名称")
    private String storeName;

    @Schema(description = "分类中文，逗号分隔")
    private String cateValues;

    @Schema(description = "品牌ID")
    private Long brandId;

    @Schema(description = "商品价格")
    private BigDecimal price;

    @Schema(description = "市场价")
    private BigDecimal otPrice;

    @Schema(description = "成本价")
    private BigDecimal cost;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "销量")
    private Integer sales;

    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "状态：false 未上架，true 上架")
    private Boolean isShow;

    @Schema(description = "虚拟销量")
    private Integer ficti;

    @Schema(description = "添加时间")
    private LocalDateTime addTime;
}
