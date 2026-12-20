package com.bill.portal.mall.points.controller;

import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.points.service.IMallPointsService;
import com.bill.portal.mall.points.vo.AppPointsGoodsVo;
import com.bill.portal.mall.points.vo.AppPointsHomeVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序积分商城公开接口
 */
@Tag(name = "商城-小程序积分商城")
@RestController
@RequestMapping("/mall/app/public/points")
@AllArgsConstructor
public class MallAppPointsController {

    private final IMallPointsService pointsService;

    @GetMapping("/home")
    @Operation(summary = "积分商城首页", description = "规则 + 上架且有库存的兑换商品")
    public R<AppPointsHomeVo> home() {
        return R.success(pointsService.home());
    }

    @GetMapping("/goods/{id:\\d+}")
    @Operation(summary = "积分兑换商品详情")
    public R<AppPointsGoodsVo> detail(@PathVariable("id") Long id) {
        return R.success(pointsService.goodsDetail(id));
    }
}