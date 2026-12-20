package com.bill.portal.mall.product.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品 tabs 数量查询条件
 */
@Data
@Schema(description = "商品 tabs 数量查询条件")
public class ProductTabCountQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "分类ID，多个逗号分隔")
    private String cateId;

    @Schema(description = "关键字搜索，支持商品名称、关键字、商品ID")
    private String keywords;
}
