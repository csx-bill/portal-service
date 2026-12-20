package com.bill.portal.mall.points.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.points.entity.MallPointsGoods;
import com.bill.portal.mall.points.entity.MallPointsRecord;
import com.bill.portal.mall.points.req.PointsAdjustReq;
import com.bill.portal.mall.points.req.PointsGoodsSaveReq;
import com.bill.portal.mall.points.req.PointsRuleSaveReq;
import com.bill.portal.mall.points.req.PointsStockReq;
import com.bill.portal.mall.points.service.IMallPointsService;
import com.bill.portal.mall.points.vo.PointsRecordVo;
import com.bill.portal.mall.points.vo.PointsRuleVo;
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
 * 积分商城管理接口
 */
@Tag(name = "商城-积分商城管理")
@Validated
@RestController
@RequestMapping("/mall/points/admin")
@AllArgsConstructor
public class MallPointsAdminController {

    private final IMallPointsService pointsService;

    @GetMapping("/rule")
    @SaCheckLogin
    @Operation(summary = "积分规则")
    public R<PointsRuleVo> rule() {
        return R.success(pointsService.rule());
    }

    @PutMapping("/rule")
    @SaCheckLogin
    @Operation(summary = "保存积分规则")
    public R<Boolean> saveRule(@Valid @RequestBody PointsRuleSaveReq req) {
        pointsService.saveRule(req);
        return R.success(true);
    }

    @GetMapping("/goods/page")
    @SaCheckLogin
    @Operation(summary = "兑换商品分页")
    public R<IPage<MallPointsGoods>> goodsPage(@ParameterObject Page<MallPointsGoods> page,
                                               @RequestParam(value = "keywords", required = false) String keywords,
                                               @RequestParam(value = "status", required = false) Boolean status) {
        return R.success(pointsService.adminGoodsPage(page, keywords, status));
    }

    @PostMapping("/goods")
    @SaCheckLogin
    @Operation(summary = "新增兑换商品")
    public R<String> createGoods(@Valid @RequestBody PointsGoodsSaveReq req) {
        return R.success(String.valueOf(pointsService.saveGoods(req)));
    }

    @PutMapping("/goods")
    @SaCheckLogin
    @Operation(summary = "修改兑换商品")
    public R<Boolean> updateGoods(@Valid @RequestBody PointsGoodsSaveReq req) {
        pointsService.updateGoods(req);
        return R.success(true);
    }

    @PutMapping("/goods/{id}/status")
    @SaCheckLogin
    @Operation(summary = "上架 / 下架兑换商品")
    public R<Boolean> goodsStatus(@PathVariable("id") Long id,
                                  @RequestParam("status") Boolean status) {
        pointsService.updateGoodsStatus(id, status);
        return R.success(true);
    }

    @PostMapping("/goods/{id}/stock")
    @SaCheckLogin
    @Operation(summary = "追加兑换库存")
    public R<Boolean> addStock(@PathVariable("id") Long id,
                               @Valid @RequestBody PointsStockReq req) {
        pointsService.addStock(id, req.getNum());
        return R.success(true);
    }

    @DeleteMapping("/goods/{id}")
    @SaCheckLogin
    @Operation(summary = "删除兑换商品")
    public R<Boolean> deleteGoods(@PathVariable("id") Long id) {
        pointsService.deleteGoods(id);
        return R.success(true);
    }

    @GetMapping("/record/page")
    @SaCheckLogin
    @Operation(summary = "兑换记录分页")
    public R<IPage<PointsRecordVo>> recordPage(@ParameterObject Page<MallPointsRecord> page) {
        return R.success(pointsService.adminRecordPage(page));
    }

    @PostMapping("/adjust/{userId}")
    @SaCheckLogin
    @Operation(summary = "调整用户积分")
    public R<Boolean> adjust(@PathVariable("userId") Long userId,
                             @Valid @RequestBody PointsAdjustReq req) {
        pointsService.adjust(userId, req.getChange(), req.getRemark());
        return R.success(true);
    }
}