package com.bill.portal.mall.product.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.product.entity.MallShippingTemplates;
import com.bill.portal.mall.product.req.FreightReq;
import com.bill.portal.mall.product.req.KeywordsQuery;
import com.bill.portal.mall.product.service.IMallRegionService;
import com.bill.portal.mall.product.service.IMallShippingTemplatesService;
import com.bill.portal.mall.product.vo.FreightInfoVo;
import com.bill.portal.mall.product.vo.RegionTreeVo;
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
 * 运费模板管理端接口，另含省市区树
 */
@Tag(name = "商城-运费模板")
@Validated
@RestController
@RequestMapping("/mall/product/freight")
@AllArgsConstructor
public class MallFreightController {

    private final IMallShippingTemplatesService shippingTemplatesService;

    private final IMallRegionService regionService;

    @GetMapping("/page")
    @SaCheckPermission("freight:list")
    @Operation(summary = "运费模板分页", description = "keywords 匹配模板名称")
    public R<IPage<MallShippingTemplates>> page(@ParameterObject Page<MallShippingTemplates> page,
                                                @ParameterObject KeywordsQuery query) {
        return R.success(shippingTemplatesService.page(page, query));
    }

    @GetMapping("/{id:\\d+}")
    @SaCheckPermission("freight:list")
    @Operation(summary = "运费模板详情", description = "含区域运费与包邮规则，title 为加方括号的路径数组 JSON 字符串")
    public R<FreightInfoVo> info(@PathVariable("id") Long id) {
        return R.success(shippingTemplatesService.info(id));
    }

    @PostMapping
    @SaCheckPermission("freight:add")
    @Operation(summary = "新增运费模板", description = "模板名称重复时拒绝，返回模板ID")
    public R<String> create(@Valid @RequestBody FreightReq req) {
        return R.success(String.valueOf(shippingTemplatesService.create(req)));
    }

    @PutMapping("/{id}")
    @SaCheckPermission("freight:update")
    @Operation(summary = "修改运费模板", description = "区域费用与包邮规则整体覆盖")
    public R<Boolean> update(@PathVariable("id") Long id, @Valid @RequestBody FreightReq req) {
        shippingTemplatesService.update(id, req);
        return R.success(true);
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission("freight:delete")
    @Operation(summary = "删除运费模板", description = "有商品使用时拒绝")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        shippingTemplatesService.delete(id);
        return R.success(true);
    }

    @GetMapping("/region-tree")
    @Operation(summary = "省市区树", description = "静态字典（mall_region），供运费模板区域选择使用")
    public R<List<RegionTreeVo>> regionTree() {
        return R.success(regionService.tree());
    }
}
