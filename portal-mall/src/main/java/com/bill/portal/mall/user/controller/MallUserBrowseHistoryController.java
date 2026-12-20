package com.bill.portal.mall.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.user.entity.MallUserBrowseHistory;
import com.bill.portal.mall.user.service.IMallUserBrowseHistoryService;
import com.bill.portal.mall.user.support.MallUserAuth;
import com.bill.portal.mall.user.vo.BrowseProductVo;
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
import org.springframework.web.bind.annotation.RestController;

/**
 * 我的浏览记录（商城用户侧，mall-mini 令牌；仅本人）
 */
@Tag(name = "商城-浏览记录")
@Validated
@RestController
@RequestMapping("/mall/user/history")
@AllArgsConstructor
public class MallUserBrowseHistoryController {

    private final IMallUserBrowseHistoryService historyService;

    @GetMapping("/page")
    @SaCheckLogin
    @Operation(summary = "浏览记录分页", description = "按最近浏览时间倒序")
    public R<IPage<BrowseProductVo>> page(@ParameterObject Page<MallUserBrowseHistory> page) {
        return R.success(historyService.page(MallUserAuth.currentUserId(), page));
    }

    @PostMapping("/{productId:\\d+}")
    @SaCheckLogin
    @Operation(summary = "记录浏览商品", description = "已存在则更新浏览时间")
    public R<Boolean> record(@PathVariable("productId") Long productId) {
        historyService.record(MallUserAuth.currentUserId(), productId);
        return R.success(true);
    }

    @DeleteMapping("/{productId:\\d+}")
    @SaCheckLogin
    @Operation(summary = "删除单条浏览记录")
    public R<Boolean> remove(@PathVariable("productId") Long productId) {
        historyService.remove(MallUserAuth.currentUserId(), productId);
        return R.success(true);
    }

    @DeleteMapping
    @SaCheckLogin
    @Operation(summary = "清空浏览记录")
    public R<Boolean> clear() {
        historyService.clear(MallUserAuth.currentUserId());
        return R.success(true);
    }
}
