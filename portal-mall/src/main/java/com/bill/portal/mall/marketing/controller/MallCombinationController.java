package com.bill.portal.mall.marketing.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.marketing.entity.MallCombination;
import com.bill.portal.mall.marketing.req.CombinationPageQuery;
import com.bill.portal.mall.marketing.req.CombinationSaveReq;
import com.bill.portal.mall.marketing.service.IMallCombinationService;
import com.bill.portal.mall.marketing.vo.CombinationInfoVo;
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
 * 拼团商品管理端接口
 */
@Tag(name = "商城-拼团商品")
@Validated
@RestController
@RequestMapping("/mall/marketing/combination")
@AllArgsConstructor
public class MallCombinationController {

    private final IMallCombinationService combinationService;

    @GetMapping("/page")
    @SaCheckPermission("combination:list")
    @Operation(summary = "拼团商品分页", description = "keywords 匹配拼团名称，isShow 过滤开启 / 关闭")
    public R<IPage<MallCombination>> page(@ParameterObject Page<MallCombination> page,
                                          @ParameterObject CombinationPageQuery query) {
        return R.success(combinationService.page(page, query));
    }

    @GetMapping("/{id:\\d+}")
    @SaCheckPermission("combination:list")
    @Operation(summary = "拼团商品详情", description = "主体字段 + 按 suk 合并主商品后的规格，供编辑 / 详情回填")
    public R<CombinationInfoVo> info(@PathVariable("id") Long id) {
        return R.success(combinationService.info(id));
    }

    @PostMapping
    @SaCheckPermission("combination:add")
    @Operation(summary = "新增拼团商品", description = "单规格时 SKU 只能一条；结束时间须晚于当前时间")
    public R<String> create(@Valid @RequestBody CombinationSaveReq req) {
        return R.success(String.valueOf(combinationService.create(req)));
    }

    @PutMapping("/{id}")
    @SaCheckPermission("combination:update")
    @Operation(summary = "修改拼团商品")
    public R<Boolean> update(@PathVariable("id") Long id, @Valid @RequestBody CombinationSaveReq req) {
        combinationService.update(id, req);
        return R.success(true);
    }

    @PutMapping("/{id}/status")
    @SaCheckPermission("combination:status")
    @Operation(summary = "开启 / 关闭拼团", description = "切换 isShow；状态未变化时拒绝")
    public R<Boolean> updateStatus(@PathVariable("id") Long id,
                                   @RequestParam("isShow") Boolean isShow) {
        combinationService.updateStatus(id, isShow);
        return R.success(true);
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission("combination:delete")
    @Operation(summary = "删除拼团商品", description = "开启中且在活动期内禁止删除")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        combinationService.delete(id);
        return R.success(true);
    }
}
