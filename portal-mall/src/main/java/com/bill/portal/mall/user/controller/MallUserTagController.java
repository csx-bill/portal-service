package com.bill.portal.mall.user.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.user.entity.MallUserTag;
import com.bill.portal.mall.user.req.UserTagReq;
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
 * 用户标签管理端接口（mall_user_tag，单字段 CRUD）
 */
@Tag(name = "商城-用户标签")
@Validated
@RestController
@RequestMapping("/mall/user/tag")
@AllArgsConstructor
public class MallUserTagController {

    private final IMallUserService userService;
    private final com.bill.portal.mall.user.mapper.MallUserTagMapper tagMapper;

    @GetMapping("/list")
    @SaCheckPermission("user:tag:list")
    @Operation(summary = "标签列表", description = "全量，按 id 升序")
    public R<List<MallUserTag>> list() {
        return R.success(tagMapper.selectList(
                Wrappers.<MallUserTag>lambdaQuery().orderByAsc(MallUserTag::getId)));
    }

    @PostMapping
    @SaCheckPermission("user:tag:save")
    @Operation(summary = "新增标签", description = "标签名称唯一")
    public R<String> create(@Valid @RequestBody UserTagReq req) {
        return R.success(String.valueOf(userService.saveTag(req)));
    }

    @PutMapping("/{id}")
    @SaCheckPermission("user:tag:update")
    @Operation(summary = "修改标签", description = "标签名称唯一（排除自身）")
    public R<Boolean> update(@PathVariable("id") Long id, @Valid @RequestBody UserTagReq req) {
        userService.updateTag(id, req);
        return R.success(true);
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission("user:tag:delete")
    @Operation(summary = "删除标签", description = "逻辑删除")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        userService.deleteTag(id);
        return R.success(true);
    }
}
