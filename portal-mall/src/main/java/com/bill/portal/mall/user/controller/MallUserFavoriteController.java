package com.bill.portal.mall.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.product.vo.AppProductVo;
import com.bill.portal.mall.user.entity.MallUserFavorite;
import com.bill.portal.mall.user.service.IMallUserFavoriteService;
import com.bill.portal.mall.user.support.MallUserAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 我的收藏（商城用户侧，mall-mini 令牌；仅本人）
 */
@Tag(name = "商城-我的收藏")
@Validated
@RestController
@RequestMapping("/mall/user/favorite")
@AllArgsConstructor
public class MallUserFavoriteController {

    private final IMallUserFavoriteService favoriteService;

    @GetMapping("/page")
    @SaCheckLogin
    @Operation(summary = "收藏商品分页", description = "按收藏时间倒序")
    public R<IPage<AppProductVo>> page(@ParameterObject Page<MallUserFavorite> page) {
        return R.success(favoriteService.page(MallUserAuth.currentUserId(), page));
    }

    @GetMapping("/check")
    @SaCheckLogin
    @Operation(summary = "是否已收藏", description = "商品详情页使用")
    public R<Boolean> check(@RequestParam("productId") Long productId) {
        return R.success(favoriteService.isFavorite(MallUserAuth.currentUserId(), productId));
    }

    @PostMapping("/{productId:\\d+}")
    @SaCheckLogin
    @Operation(summary = "收藏商品", description = "重复收藏幂等")
    public R<Boolean> add(@PathVariable("productId") Long productId) {
        favoriteService.add(MallUserAuth.currentUserId(), productId);
        return R.success(true);
    }

    @DeleteMapping("/{productId:\\d+}")
    @SaCheckLogin
    @Operation(summary = "取消收藏", description = "物理删除")
    public R<Boolean> remove(@PathVariable("productId") Long productId) {
        favoriteService.remove(MallUserAuth.currentUserId(), productId);
        return R.success(true);
    }
}
