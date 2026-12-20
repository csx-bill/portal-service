package com.bill.portal.mall.marketing.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.marketing.service.IMallCombinationUserService;
import com.bill.portal.mall.marketing.vo.AppCombinationTeamVo;
import com.bill.portal.mall.user.support.MallUserAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序拼团参与接口（登录）
 */
@Tag(name = "商城-我的拼团")
@RestController
@RequestMapping("/mall/combination")
@AllArgsConstructor
public class MallCombinationAppController {

    private final IMallCombinationUserService combinationUserService;

    @PostMapping("/{id:\\d+}/team")
    @SaCheckLogin
    @Operation(summary = "发起拼团")
    public R<AppCombinationTeamVo> createTeam(@PathVariable("id") Long id) {
        return R.success(combinationUserService.createTeam(MallUserAuth.currentUserId(), id));
    }
}