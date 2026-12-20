package com.bill.portal.mall.product.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.req.AppProductPageQuery;
import com.bill.portal.mall.product.service.IMallAppProductService;
import com.bill.portal.mall.product.vo.AppHomeVo;
import com.bill.portal.mall.product.vo.AppProductDetailVo;
import com.bill.portal.mall.product.vo.AppProductVo;
import com.bill.portal.mall.product.vo.CategoryTreeVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 小程序公开商品接口（匿名浏览；租户/客户端拦截器仍生效）
 */
@Tag(name = "商城小程序-公开商品")
@Validated
@RestController
@RequestMapping("/mall/app/public")
@AllArgsConstructor
public class MallAppPublicController {

    private final IMallAppProductService appProductService;

    @GetMapping("/home")
    @Operation(summary = "首页", description = "固定布局：分类 + 热卖 / 新品 / 推荐，仅上架商品")
    public R<AppHomeVo> home() {
        return R.success(appProductService.home());
    }

    @GetMapping("/product/page")
    @Operation(summary = "商品分页", description = "只返回上架商品；父分类自动包含下级分类")
    public R<IPage<AppProductVo>> page(@ParameterObject Page<MallProduct> page,
                                       @ParameterObject AppProductPageQuery query) {
        return R.success(appProductService.page(page, query));
    }

    @GetMapping("/product/{id:\\d+}")
    @Operation(summary = "商品详情", description = "只返回上架商品与上架 SKU；不含成本/条码")
    public R<AppProductDetailVo> detail(@PathVariable("id") Long id) {
        return R.success(appProductService.detail(id));
    }

    @GetMapping("/category/tree")
    @Operation(summary = "启用分类树")
    public R<List<CategoryTreeVo>> categories() {
        return R.success(appProductService.categories());
    }
}