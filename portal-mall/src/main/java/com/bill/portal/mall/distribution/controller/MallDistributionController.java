package com.bill.portal.mall.distribution.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.distribution.req.DistributionConfigReq;
import com.bill.portal.mall.distribution.req.DistributionProductReq;
import com.bill.portal.mall.distribution.service.IMallDistributionService;
import com.bill.portal.mall.distribution.vo.DistributionConfigVo;
import com.bill.portal.mall.distribution.vo.DistributionProductVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 分销管理端接口：分销设置 + 商品返佣配置。
 * 推广员 / 推广订单 / 佣金记录 / 提现等用户与订单依赖侧，随商城用户、订单模块一起补。
 */
@Tag(name = "商城-分销")
@Validated
@RestController
@RequestMapping("/mall/distribution")
@AllArgsConstructor
public class MallDistributionController {

    private final IMallDistributionService distributionService;

    @GetMapping("/config")
    @SaCheckPermission("distribution:config:list")
    @Operation(summary = "分销设置", description = "还没有保存过时返回参考默认值")
    public R<DistributionConfigVo> getConfig() {
        return R.success(distributionService.getConfig());
    }

    @PutMapping("/config")
    @SaCheckPermission("distribution:config:update")
    @Operation(summary = "保存分销设置", description = "一二级返佣比例相加不能超过 100")
    public R<Boolean> saveConfig(@Valid @RequestBody DistributionConfigReq req) {
        distributionService.saveConfig(req);
        return R.success(true);
    }

    @GetMapping("/product/{productId:\\d+}")
    @SaCheckPermission("distribution:product:list")
    @Operation(summary = "商品返佣配置", description = "funcStatus 为分销总开关；skus 已按 skuId 与商品当前规格合并")
    public R<DistributionProductVo> getProductSettings(@PathVariable("productId") Long productId) {
        return R.success(distributionService.getProductSettings(productId));
    }

    @PutMapping("/product/{productId:\\d+}")
    @SaCheckPermission("distribution:product:update")
    @Operation(summary = "保存商品返佣配置", description = "产品行 upsert，SKU 金额整体删旧插新")
    public R<Boolean> saveProductSettings(@PathVariable("productId") Long productId,
                                          @Valid @RequestBody DistributionProductReq req) {
        distributionService.saveProductSettings(productId, req);
        return R.success(true);
    }
}
