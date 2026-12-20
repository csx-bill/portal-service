package com.bill.portal.mall.product.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.product.entity.MallSearchHot;
import com.bill.portal.mall.product.req.SearchHotSaveReq;
import com.bill.portal.mall.product.service.IMallSearchHotService;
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
 * 搜索热词管理端接口
 */
@Tag(name = "商城-搜索热词")
@Validated
@RestController
@RequestMapping("/mall/search/hot")
@AllArgsConstructor
public class MallSearchHotController {

    private final IMallSearchHotService searchHotService;

    @GetMapping("/page")
    @SaCheckPermission("searchHot:list")
    @Operation(summary = "搜索热词分页")
    public R<IPage<MallSearchHot>> page(@ParameterObject Page<MallSearchHot> page,
                                        @RequestParam(value = "keyword", required = false) String keyword,
                                        @RequestParam(value = "status", required = false) Boolean status) {
        return R.success(searchHotService.adminPage(page, keyword, status));
    }

    @PostMapping
    @SaCheckPermission("searchHot:add")
    @Operation(summary = "新增搜索热词")
    public R<String> create(@Valid @RequestBody SearchHotSaveReq req) {
        return R.success(String.valueOf(searchHotService.create(req)));
    }

    @PutMapping("/{id:\\d+}")
    @SaCheckPermission("searchHot:update")
    @Operation(summary = "修改搜索热词")
    public R<Boolean> update(@PathVariable("id") Long id,
                             @Valid @RequestBody SearchHotSaveReq req) {
        searchHotService.update(id, req);
        return R.success(true);
    }

    @DeleteMapping("/{id:\\d+}")
    @SaCheckPermission("searchHot:delete")
    @Operation(summary = "删除搜索热词")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        searchHotService.delete(id);
        return R.success(true);
    }
}
