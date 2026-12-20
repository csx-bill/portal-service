package com.bill.portal.mall.product.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.req.ProductPageQuery;
import com.bill.portal.mall.product.req.ProductSaveReq;
import com.bill.portal.mall.product.req.ProductStockReq;
import com.bill.portal.mall.product.req.ProductTabCountQuery;
import com.bill.portal.mall.product.service.IMallProductService;
import com.bill.portal.mall.product.vo.ProductInfoVo;
import com.bill.portal.mall.product.vo.ProductTabCountVo;
import com.bill.portal.mall.product.vo.ProductVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商品管理接口
 */
@Tag(name = "商城-商品管理")
@Validated
@RestController
@RequestMapping("/mall/product")
@AllArgsConstructor
public class MallProductController {

    private final IMallProductService productService;

    @GetMapping("/page")
    @SaCheckPermission("product:list")
    @Operation(summary = "商品分页", description = "type：1 出售中，2 仓库中，3 已售罄，4 警戒库存；行数据附规格、SKU、详情、分类名")
    public R<IPage<ProductVo>> page(@ParameterObject Page<MallProduct> page,
                                    @ParameterObject @Valid ProductPageQuery query) {
        return R.success(productService.page(page, query));
    }

    @GetMapping("/tab/count")
    @SaCheckPermission("product:list")
    @Operation(summary = "商品页签数量", description = "按关键字/分类过滤后各页签的商品数")
    public R<List<ProductTabCountVo>> tabCount(@ParameterObject ProductTabCountQuery query) {
        return R.success(productService.tabCount(query));
    }

    @GetMapping("/{id:\\d+}")
    @SaCheckPermission("product:list")
    @Operation(summary = "商品详情", description = "编辑页回填：规格带规格值，SKU 带属性数组，附详情与保障服务")
    public R<ProductInfoVo> info(@PathVariable("id") Long id) {
        return R.success(productService.info(id));
    }

    @PostMapping
    @SaCheckPermission("product:add")
    @Operation(summary = "新增商品", description = "新增的商品默认未上架，返回商品ID")
    public R<String> create(@Valid @RequestBody ProductSaveReq req) {
        return R.success(String.valueOf(productService.create(req)));
    }

    @PutMapping
    @SaCheckPermission("product:update")
    @Operation(summary = "修改商品", description = "带 id 的 SKU 原地更新，其余 SKU、规格、规格值整体重建")
    public R<Boolean> update(@Valid @RequestBody ProductSaveReq req) {
        productService.update(req);
        return R.success(true);
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission("product:delete")
    @Operation(summary = "删除商品", description = "逻辑删除，删除后不再出现在任何页签")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        productService.delete(id);
        return R.success(true);
    }

    @PutMapping("/{id}/on-sale")
    @SaCheckPermission("product:onSale")
    @Operation(summary = "上架")
    public R<Boolean> onSale(@PathVariable("id") Long id) {
        productService.onSale(id);
        return R.success(true);
    }

    @PutMapping("/{id}/off-sale")
    @SaCheckPermission("product:offSale")
    @Operation(summary = "下架")
    public R<Boolean> offSale(@PathVariable("id") Long id) {
        productService.offSale(id);
        return R.success(true);
    }

    @PostMapping("/sku/stock")
    @SaCheckPermission("product:stock")
    @Operation(summary = "快捷添加库存", description = "商品与各 SKU 库存累加，SKU 按 version 做并发控制")
    public R<Boolean> addStock(@Valid @RequestBody ProductStockReq req) {
        productService.addStock(req);
        return R.success(true);
    }
}
