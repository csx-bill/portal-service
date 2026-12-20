package com.bill.portal.mall.marketing.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.marketing.entity.MallCoupon;
import com.bill.portal.mall.marketing.req.CouponPageQuery;
import com.bill.portal.mall.marketing.req.CouponSaveReq;
import com.bill.portal.mall.marketing.service.IMallCouponService;
import com.bill.portal.mall.marketing.vo.CouponInfoVo;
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
 * 优惠券管理端接口
 * <p>
 * 编辑即「复制新增」：复制走详情回填 + 新增，没有原地修改接口。
 */
@Tag(name = "商城-优惠券")
@Validated
@RestController
@RequestMapping("/mall/marketing/coupon")
@AllArgsConstructor
public class MallCouponController {

    private final IMallCouponService couponService;

    @GetMapping("/page")
    @SaCheckPermission("coupon:list")
    @Operation(summary = "优惠券分页", description = "name 模糊匹配，status 过滤开启 / 关闭，sort、id 倒序")
    public R<IPage<MallCoupon>> page(@ParameterObject Page<MallCoupon> page,
                                     @ParameterObject CouponPageQuery query) {
        return R.success(couponService.page(page, query));
    }

    @GetMapping("/{id:\\d+}")
    @SaCheckPermission("coupon:list")
    @Operation(summary = "优惠券详情", description = "供复制 / 回填使用，商品券时附带关联的商品卡片")
    public R<CouponInfoVo> info(@PathVariable("id") Long id) {
        return R.success(couponService.info(id));
    }

    @PostMapping
    @SaCheckPermission("coupon:add")
    @Operation(summary = "新增优惠券", description = "复制新增也走本接口，返回新券 ID")
    public R<String> create(@Valid @RequestBody CouponSaveReq req) {
        return R.success(String.valueOf(couponService.create(req)));
    }

    @PutMapping("/{id}/status")
    @SaCheckPermission("coupon:update")
    @Operation(summary = "开启 / 关闭优惠券", description = "状态未变化时拒绝")
    public R<Boolean> updateStatus(@PathVariable("id") Long id,
                                   @RequestParam("status") Boolean status) {
        couponService.updateStatus(id, status);
        return R.success(true);
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission("coupon:delete")
    @Operation(summary = "删除优惠券", description = "逻辑删除")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        couponService.delete(id);
        return R.success(true);
    }
}
