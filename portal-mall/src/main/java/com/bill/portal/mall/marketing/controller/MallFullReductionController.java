package com.bill.portal.mall.marketing.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.marketing.entity.MallFullReduction;
import com.bill.portal.mall.marketing.req.FullReductionSaveReq;
import com.bill.portal.mall.marketing.service.IMallFullReductionService;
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

/**
 * 满减活动管理端接口
 */
@Tag(name = "商城-满减活动")
@Validated
@RestController
@RequestMapping("/mall/marketing/full-reduction")
@AllArgsConstructor
public class MallFullReductionController {

    private final IMallFullReductionService fullReductionService;

    @GetMapping("/page")
    @SaCheckPermission("fullReduction:list")
    @Operation(summary = "满减活动分页")
    public R<IPage<MallFullReduction>> page(@ParameterObject Page<MallFullReduction> page,
                                            @RequestParam(value = "name", required = false) String name,
                                            @RequestParam(value = "status", required = false) Boolean status) {
        return R.success(fullReductionService.adminPage(page, name, status));
    }

    @PostMapping
    @SaCheckPermission("fullReduction:save")
    @Operation(summary = "新增满减活动")
    public R<String> create(@Valid @RequestBody FullReductionSaveReq req) {
        return R.success(String.valueOf(fullReductionService.create(req)));
    }

    @PutMapping("/{id:\\d+}")
    @SaCheckPermission("fullReduction:update")
    @Operation(summary = "修改满减活动")
    public R<Boolean> update(@PathVariable("id") Long id,
                             @Valid @RequestBody FullReductionSaveReq req) {
        fullReductionService.update(id, req);
        return R.success(true);
    }

    @DeleteMapping("/{id:\\d+}")
    @SaCheckPermission("fullReduction:delete")
    @Operation(summary = "删除满减活动")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        fullReductionService.delete(id);
        return R.success(true);
    }
}
