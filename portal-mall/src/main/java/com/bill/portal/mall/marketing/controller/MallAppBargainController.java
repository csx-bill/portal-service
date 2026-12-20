package com.bill.portal.mall.marketing.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.marketing.service.IMallBargainUserService;
import com.bill.portal.mall.marketing.vo.AppBargainDetailVo;
import com.bill.portal.mall.marketing.vo.AppBargainRecordVo;
import com.bill.portal.mall.marketing.vo.AppBargainVo;
import com.bill.portal.mall.user.support.MallUserAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 小程序砍价公开接口
 */
@Tag(name = "商城-小程序砍价")
@RestController
@RequestMapping("/mall/app/public/bargain")
@AllArgsConstructor
public class MallAppBargainController {

    private final IMallBargainUserService bargainUserService;

    @GetMapping("/list")
    @Operation(summary = "砍价商品列表")
    public R<List<AppBargainVo>> list(@RequestParam(value = "limit", required = false) Integer limit) {
        return R.success(bargainUserService.appList(limit == null ? 10 : limit));
    }

    @GetMapping("/record/{recordId:\\d+}")
    @Operation(summary = "砍价分享记录", description = "好友打开分享链接时查看帮砍进度")
    public R<AppBargainRecordVo> record(@PathVariable("recordId") Long recordId) {
        return R.success(bargainUserService.recordForShare(recordId));
    }

    @GetMapping("/{id:\\d+}")
    @Operation(summary = "砍价商品详情", description = "登录时附带当前用户最新砍价记录")
    public R<AppBargainDetailVo> detail(@PathVariable("id") Long id) {
        Long userId = null;
        try {
            if (StpUtil.isLogin()) {
                userId = MallUserAuth.currentUserId();
            }
        } catch (Exception e) {
            // 匿名访问
        }
        return R.success(bargainUserService.appDetail(id, userId));
    }
}