package com.bill.portal.mall.product.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.product.entity.MallBrand;
import com.bill.portal.mall.product.req.BrandSaveReq;
import com.bill.portal.mall.product.service.IMallBrandService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商品品牌管理接口
 */
@Tag(name = "商城-品牌管理")
@Validated
@RestController
@RequestMapping("/mall/brand")
@AllArgsConstructor
public class MallBrandController {

    private final IMallBrandService brandService;

    @GetMapping("/page")
    @SaCheckPermission("brand:list")
    @Operation(summary = "品牌分页")
    public R<IPage<MallBrand>> page(@ParameterObject Page<MallBrand> page,
                                    @RequestParam(value = "name", required = false) String name,
                                    @RequestParam(value = "status", required = false) Boolean status) {
        return R.success(brandService.adminPage(page, name, status));
    }

    @GetMapping("/list")
    @SaCheckLogin
    @Operation(summary = "品牌下拉列表", description = "商品编辑选择品牌使用")
    public R<List<MallBrand>> list() {
        return R.success(brandService.listAll());
    }

    @PostMapping
    @SaCheckPermission("brand:add")
    @Operation(summary = "新增品牌")
    public R<String> create(@Valid @RequestBody BrandSaveReq req) {
        return R.success(String.valueOf(brandService.create(req)));
    }

    @PutMapping("/{id:\\d+}")
    @SaCheckPermission("brand:update")
    @Operation(summary = "修改品牌")
    public R<Boolean> update(@PathVariable("id") Long id,
                             @Valid @RequestBody BrandSaveReq req) {
        brandService.update(id, req);
        return R.success(true);
    }

    @DeleteMapping("/{id:\\d+}")
    @SaCheckPermission("brand:delete")
    @Operation(summary = "删除品牌")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        brandService.delete(id);
        return R.success(true);
    }
}
