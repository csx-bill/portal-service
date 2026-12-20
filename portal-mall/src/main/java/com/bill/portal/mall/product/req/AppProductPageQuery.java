package com.bill.portal.mall.product.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 小程序商品列表查询
 */
@Data
@Schema(description = "小程序商品列表查询")
public class AppProductPageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "分类ID，传父分类时自动包含其下全部子分类")
    private Long cateId;

    @Schema(description = "关键字：商品ID / 名称 / 关键字")
    private String keywords;
}