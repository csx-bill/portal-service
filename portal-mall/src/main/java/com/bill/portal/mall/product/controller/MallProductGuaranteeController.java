package com.bill.portal.mall.product.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.product.entity.MallProductGuarantee;
import com.bill.portal.mall.product.req.ProductGuaranteeReq;
import com.bill.portal.mall.product.service.IMallProductGuaranteeService;
import com.bill.portal.mall.product.vo.ProductGuaranteeVo;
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
 * 商品保障服务接口
 */
@Tag(name = "商城-保障服务")
@Validated
@RestController
@RequestMapping("/mall/product/guarantee")
@AllArgsConstructor
public class MallProductGuaranteeController {

    private final IMallProductGuaranteeService guaranteeService;

    @GetMapping("/list")
    @SaCheckPermission("productGuarantee:list")
    @Operation(summary = "保障服务列表", description = "isShow 为 true 时只返回显示中的；附使用商品数")
    public R<List<ProductGuaranteeVo>> list(@RequestParam(value = "isShow", required = false, defaultValue = "false") Boolean isShow) {
        return R.success(guaranteeService.list(isShow));
    }

    @GetMapping("/{id:\\d+}")
    @SaCheckPermission("productGuarantee:list")
    @Operation(summary = "保障服务详情", description = "编辑抽屉回填用")
    public R<MallProductGuarantee> info(@PathVariable("id") Long id) {
        MallProductGuarantee guarantee = guaranteeService.getById(id);
        if (guarantee == null) {
            throw new CheckedException("商品保障服务不存在");
        }
        return R.success(guarantee);
    }

    @PostMapping
    @SaCheckPermission("productGuarantee:add")
    @Operation(summary = "新增保障服务", description = "名称重复时拒绝，返回保障服务ID")
    public R<String> add(@Valid @RequestBody ProductGuaranteeReq req) {
        return R.success(String.valueOf(guaranteeService.add(req)));
    }

    @PutMapping
    @SaCheckPermission("productGuarantee:update")
    @Operation(summary = "修改保障服务")
    public R<Boolean> edit(@Valid @RequestBody ProductGuaranteeReq req) {
        guaranteeService.edit(req);
        return R.success(true);
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission("productGuarantee:delete")
    @Operation(summary = "删除保障服务", description = "有商品使用时拒绝")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        guaranteeService.delete(id);
        return R.success(true);
    }

    @PutMapping("/{id}/show")
    @SaCheckPermission("productGuarantee:update")
    @Operation(summary = "切换保障服务显示状态")
    public R<Boolean> updateShowStatus(@PathVariable("id") Long id) {
        guaranteeService.updateShowStatus(id);
        return R.success(true);
    }
}
