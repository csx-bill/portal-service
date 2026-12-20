package com.bill.portal.mall.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.user.entity.MallUserGrowthLog;
import com.bill.portal.mall.user.entity.MallUserLevel;
import com.bill.portal.mall.user.req.UserGrowthAdjustReq;
import com.bill.portal.mall.user.req.UserLevelSaveReq;
import com.bill.portal.mall.user.service.IMallUserGrowthService;
import com.bill.portal.mall.user.service.IMallUserLevelService;
import com.bill.portal.mall.user.support.MallUserAuth;
import com.bill.portal.mall.user.vo.UserLevelInfoVo;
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
 * 会员等级规则（管理端）与我的等级/成长值（商城用户侧）
 */
@Tag(name = "商城-会员等级")
@Validated
@RestController
@RequestMapping("/mall/user/level")
@AllArgsConstructor
public class MallUserLevelController {

    private final IMallUserLevelService levelService;
    private final IMallUserGrowthService growthService;

    @GetMapping("/page")
    @SaCheckPermission("user:level:list")
    @Operation(summary = "会员等级分页")
    public R<IPage<MallUserLevel>> page(@ParameterObject Page<MallUserLevel> page,
                                        @RequestParam(value = "name", required = false) String name,
                                        @RequestParam(value = "status", required = false) Boolean status) {
        return R.success(levelService.adminPage(page, name, status));
    }

    @PostMapping
    @SaCheckPermission("user:level:save")
    @Operation(summary = "新增会员等级")
    public R<String> create(@Valid @RequestBody UserLevelSaveReq req) {
        return R.success(String.valueOf(levelService.create(req)));
    }

    @PutMapping("/{id:\\d+}")
    @SaCheckPermission("user:level:update")
    @Operation(summary = "修改会员等级")
    public R<Boolean> update(@PathVariable("id") Long id,
                             @Valid @RequestBody UserLevelSaveReq req) {
        levelService.update(id, req);
        return R.success(true);
    }

    @DeleteMapping("/{id:\\d+}")
    @SaCheckPermission("user:level:delete")
    @Operation(summary = "删除会员等级")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        levelService.delete(id);
        return R.success(true);
    }

    @PostMapping("/adjust/{userId:\\d+}")
    @SaCheckPermission("user:level:update")
    @Operation(summary = "调整用户成长值", description = "正数增加，负数扣减，写成长值流水")
    public R<Boolean> adjust(@PathVariable("userId") Long userId,
                             @Valid @RequestBody UserGrowthAdjustReq req) {
        growthService.adjust(userId, req.getChange() == null ? 0 : req.getChange(), req.getRemark());
        return R.success(true);
    }

    // ==================== 商城用户本人 ====================

    @GetMapping("/mine")
    @SaCheckLogin
    @Operation(summary = "我的会员等级与成长值")
    public R<UserLevelInfoVo> mine() {
        return R.success(growthService.info(MallUserAuth.currentUserId()));
    }

    @GetMapping("/logs")
    @SaCheckLogin
    @Operation(summary = "我的成长值流水")
    public R<IPage<MallUserGrowthLog>> logs(@ParameterObject Page<MallUserGrowthLog> page) {
        return R.success(growthService.logs(MallUserAuth.currentUserId(), page));
    }
}
