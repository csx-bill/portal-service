package com.bill.portal.mall.product.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品管理列表查询
 */
@Data
@Schema(description = "商品管理列表查询")
public class ProductPageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "商品类型不能为空")
    @Min(value = 1, message = "未知的商品类型")
    @Max(value = 4, message = "未知的商品类型")
    @Schema(description = "类型：1 出售中（已上架），2 仓库中（未上架），3 已售罄，4 警戒库存")
    private Integer type;

    @Schema(description = "分类ID，多个逗号分隔")
    private String cateId;

    @Schema(description = "关键字搜索，支持商品名称、关键字、商品ID")
    private String keywords;
}
