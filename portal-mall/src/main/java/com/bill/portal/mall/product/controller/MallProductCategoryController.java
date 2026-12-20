package com.bill.portal.mall.product.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.product.entity.MallCategory;
import com.bill.portal.mall.product.req.CategorySaveReq;
import com.bill.portal.mall.product.service.IMallCategoryService;
import com.bill.portal.mall.product.vo.CategoryTreeVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商品分类管理端接口
 */
@Tag(name = "商城-商品分类")
@Validated
@RestController
@RequestMapping("/mall/product/category")
@AllArgsConstructor
public class MallProductCategoryController {

    private final IMallCategoryService categoryService;

    @GetMapping("/tree")
    @SaCheckPermission("category:list")
    @Operation(summary = "分类树", description = "status：-1 全部，0 失效，1 正常；name 模糊搜索")
    public R<List<CategoryTreeVo>> tree(@RequestParam(value = "status", required = false, defaultValue = "-1") Integer status,
                                        @RequestParam(value = "name", required = false) String name) {
        return R.success(categoryService.tree(status, name));
    }

    @GetMapping("/{id}")
    @SaCheckPermission("category:list")
    @Operation(summary = "分类详情")
    public R<MallCategory> info(@PathVariable("id") Long id) {
        return R.success(categoryService.getById(id));
    }

    @PostMapping
    @SaCheckPermission("category:add")
    @Operation(summary = "新增分类", description = "同级同名不允许，返回分类ID")
    public R<String> create(@Valid @RequestBody CategorySaveReq req) {
        return R.success(String.valueOf(categoryService.create(req)));
    }

    @PutMapping("/{id}")
    @SaCheckPermission("category:update")
    @Operation(summary = "修改分类", description = "禁用时连同全部下级一起失效，启用时把全部上级一并启用")
    public R<Boolean> update(@PathVariable("id") Long id, @Valid @RequestBody CategorySaveReq req) {
        categoryService.update(id, req);
        return R.success(true);
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission("category:delete")
    @Operation(summary = "删除分类", description = "存在下级时拒绝删除")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        categoryService.delete(id);
        return R.success(true);
    }

    @PutMapping("/{id}/status")
    @SaCheckPermission("category:update")
    @Operation(summary = "切换分类状态", description = "启用 / 失效")
    public R<Boolean> updateStatus(@PathVariable("id") Long id) {
        categoryService.updateStatus(id);
        return R.success(true);
    }
}
