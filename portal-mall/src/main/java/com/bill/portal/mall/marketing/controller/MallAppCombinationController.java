package com.bill.portal.mall.marketing.controller;

import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.marketing.service.IMallCombinationUserService;
import com.bill.portal.mall.marketing.vo.AppCombinationDetailVo;
import com.bill.portal.mall.marketing.vo.AppCombinationTeamVo;
import com.bill.portal.mall.marketing.vo.AppCombinationVo;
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
 * 小程序拼团公开接口
 */
@Tag(name = "商城-小程序拼团")
@RestController
@RequestMapping("/mall/app/public/combination")
@AllArgsConstructor
public class MallAppCombinationController {

    private final IMallCombinationUserService combinationUserService;

    @GetMapping("/list")
    @Operation(summary = "拼团商品列表")
    public R<List<AppCombinationVo>> list(@RequestParam(value = "limit", required = false) Integer limit) {
        return R.success(combinationUserService.appList(limit == null ? 10 : limit));
    }

    @GetMapping("/{id:\\d+}")
    @Operation(summary = "拼团商品详情", description = "含活动 SKU 与正在拼的团")
    public R<AppCombinationDetailVo> detail(@PathVariable("id") Long id) {
        return R.success(combinationUserService.appDetail(id, null));
    }

    @GetMapping("/{id:\\d+}/teams")
    @Operation(summary = "正在拼的团")
    public R<List<AppCombinationTeamVo>> teams(@PathVariable("id") Long id) {
        return R.success(combinationUserService.teams(id));
    }

    @GetMapping("/team/{teamId:\\d+}")
    @Operation(summary = "拼团团详情")
    public R<AppCombinationTeamVo> team(@PathVariable("teamId") Long teamId) {
        return R.success(combinationUserService.team(teamId));
    }
}