package com.bill.portal.mall.user.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.user.entity.MallUserGroup;
import com.bill.portal.mall.user.req.UserGroupReq;
import com.bill.portal.mall.user.service.IMallUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户分组管理端接口（mall_user_group，单字段 CRUD）
 */
@Tag(name = "商城-用户分组")
@Validated
@RestController
@RequestMapping("/mall/user/group")
@AllArgsConstructor
public class MallUserGroupController {

    private final IMallUserService userService;
    private final com.bill.portal.mall.user.mapper.MallUserGroupMapper groupMapper;

    @GetMapping("/list")
    @SaCheckPermission("user:group:list")
    @Operation(summary = "分组列表", description = "全量，按 id 升序")
    public R<List<MallUserGroup>> list() {
        return R.success(groupMapper.selectList(
                Wrappers.<MallUserGroup>lambdaQuery().orderByAsc(MallUserGroup::getId)));
    }

    @PostMapping
    @SaCheckPermission("user:group:save")
    @Operation(summary = "新增分组", description = "分组名称唯一")
    public R<String> create(@Valid @RequestBody UserGroupReq req) {
        return R.success(String.valueOf(userService.saveGroup(req)));
    }

    @PutMapping("/{id}")
    @SaCheckPermission("user:group:update")
    @Operation(summary = "修改分组", description = "分组名称唯一（排除自身）")
    public R<Boolean> update(@PathVariable("id") Long id, @Valid @RequestBody UserGroupReq req) {
        userService.updateGroup(id, req);
        return R.success(true);
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission("user:group:delete")
    @Operation(summary = "删除分组", description = "逻辑删除")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        userService.deleteGroup(id);
        return R.success(true);
    }
}
