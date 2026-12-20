package com.bill.portal.mall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 小程序首页（固定布局 P0）
 */
@Data
@Schema(description = "小程序首页")
public class AppHomeVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "启用分类树")
    private List<CategoryTreeVo> categories;

    @Schema(description = "热卖商品")
    private List<AppProductVo> hotProducts;

    @Schema(description = "新品")
    private List<AppProductVo> newProducts;

    @Schema(description = "推荐商品")
    private List<AppProductVo> recommendProducts;
}