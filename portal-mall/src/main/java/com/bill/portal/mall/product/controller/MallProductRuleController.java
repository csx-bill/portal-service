package com.bill.portal.mall.product.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.product.entity.MallProductRule;
import com.bill.portal.mall.product.req.KeywordsQuery;
import com.bill.portal.mall.product.req.ProductRuleReq;
import com.bill.portal.mall.product.service.IMallProductRuleService;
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

import java.util.Arrays;
import java.util.List;

/**
 * 商品规格模板接口
 */
@Tag(name = "商城-商品规格")
@Validated
@RestController
@RequestMapping("/mall/product/rule")
@AllArgsConstructor
public class MallProductRuleController {

    private final IMallProductRuleService productRuleService;

    @GetMapping("/page")
    @SaCheckPermission("productRule:list")
    @Operation(summary = "规格模板分页", description = "keywords 匹配规格名称或规格值")
    public R<IPage<MallProductRule>> page(@ParameterObject Page<MallProductRule> page,
                                          @ParameterObject KeywordsQuery query) {
        return R.success(productRuleService.page(page, query));
    }

    @GetMapping("/{id}")
    @SaCheckPermission("productRule:list")
    @Operation(summary = "规格模板详情")
    public R<MallProductRule> info(@PathVariable("id") Long id) {
        return R.success(productRuleService.getById(id));
    }

    @PostMapping
    @SaCheckPermission("productRule:add")
    @Operation(summary = "新增规格模板", description = "规格名称重复时拒绝，返回模板ID")
    public R<String> create(@Valid @RequestBody ProductRuleReq req) {
        return R.success(String.valueOf(productRuleService.create(req)));
    }

    @PutMapping
    @SaCheckPermission("productRule:update")
    @Operation(summary = "修改规格模板")
    public R<Boolean> update(@Valid @RequestBody ProductRuleReq req) {
        productRuleService.update(req);
        return R.success(true);
    }

    @DeleteMapping("/{ids}")
    @SaCheckPermission("productRule:delete")
    @Operation(summary = "删除规格模板", description = "ids 为英文逗号分隔，支持批量")
    public R<Boolean> delete(@PathVariable("ids") String ids) {
        productRuleService.delete(Arrays.stream(ids.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::valueOf)
                .toList());
        return R.success(true);
    }
}
