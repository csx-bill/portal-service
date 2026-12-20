package com.bill.portal.mall.marketing.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.marketing.entity.MallBargain;
import com.bill.portal.mall.marketing.req.BargainPageQuery;
import com.bill.portal.mall.marketing.req.BargainSaveReq;
import com.bill.portal.mall.marketing.service.IMallBargainService;
import com.bill.portal.mall.marketing.vo.BargainInfoVo;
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
 * 砍价商品管理端接口
 */
@Tag(name = "商城-砍价商品")
@Validated
@RestController
@RequestMapping("/mall/marketing/bargain")
@AllArgsConstructor
public class MallBargainController {

    private final IMallBargainService bargainService;

    @GetMapping("/page")
    @SaCheckPermission("bargain:list")
    @Operation(summary = "砍价商品分页", description = "keywords 匹配活动名称 / 商品名称，status 过滤开启 / 关闭")
    public R<IPage<MallBargain>> page(@ParameterObject Page<MallBargain> page,
                                      @ParameterObject BargainPageQuery query) {
        return R.success(bargainService.page(page, query));
    }

    @GetMapping("/{id:\\d+}")
    @SaCheckPermission("bargain:list")
    @Operation(summary = "砍价商品详情", description = "主体字段 + 按 suk 合并主商品后的规格，供编辑 / 详情回填")
    public R<BargainInfoVo> info(@PathVariable("id") Long id) {
        return R.success(bargainService.info(id));
    }

    @PostMapping
    @SaCheckPermission("bargain:add")
    @Operation(summary = "新增砍价商品", description = "单规格；起始金额 - 最低价 ≥ peopleNum × 0.01")
    public R<String> create(@Valid @RequestBody BargainSaveReq req) {
        return R.success(String.valueOf(bargainService.create(req)));
    }

    @PutMapping("/{id}")
    @SaCheckPermission("bargain:update")
    @Operation(summary = "修改砍价商品", description = "活动进行中禁止修改")
    public R<Boolean> update(@PathVariable("id") Long id, @Valid @RequestBody BargainSaveReq req) {
        bargainService.update(id, req);
        return R.success(true);
    }

    @PutMapping("/{id}/status")
    @SaCheckPermission("bargain:status")
    @Operation(summary = "开启 / 关闭砍价", description = "开启前校验关联主商品存在；状态未变化时拒绝")
    public R<Boolean> updateStatus(@PathVariable("id") Long id,
                                   @RequestParam("status") Boolean status) {
        bargainService.updateStatus(id, status);
        return R.success(true);
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission("bargain:delete")
    @Operation(summary = "删除砍价商品", description = "活动进行中禁止删除")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        bargainService.delete(id);
        return R.success(true);
    }
}
