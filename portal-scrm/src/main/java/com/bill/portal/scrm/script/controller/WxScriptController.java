package com.bill.portal.scrm.script.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.scrm.script.entity.WxScript;
import com.bill.portal.scrm.script.req.WxScriptGroupSaveReq;
import com.bill.portal.scrm.script.req.WxScriptPageQuery;
import com.bill.portal.scrm.script.req.WxScriptSaveReq;
import com.bill.portal.scrm.script.service.IWxScriptGroupService;
import com.bill.portal.scrm.script.service.IWxScriptService;
import com.bill.portal.scrm.script.vo.WxScriptGroupVo;
import com.bill.portal.scrm.script.vo.WxScriptVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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

import java.util.List;

/**
 * 话术库（分组 + 话术条目，条目为多段混合内容 text/image/video/link）。
 * H5 端只读浏览；增删改接口供后续 PC 管理页使用。
 */
@Tag(name = "话术库管理")
@Validated
@RestController
@RequestMapping("/scrm/script")
@AllArgsConstructor
public class WxScriptController {

    private final IWxScriptGroupService wxScriptGroupService;
    private final IWxScriptService wxScriptService;

    @GetMapping("/group/list")
    @Operation(summary = "分组列表", description = "按 sort 升序，附每组话术数量")
    public R<List<WxScriptGroupVo>> groupList(@NotBlank @RequestParam("corpId") String corpId) {
        return R.success(wxScriptGroupService.listWithCount(corpId));
    }

    @PostMapping("/group")
    @SaCheckPermission("scriptGroup:add")
    @Operation(summary = "新建分组")
    public R<String> createGroup(@Valid @RequestBody WxScriptGroupSaveReq req) {
        return R.success(String.valueOf(wxScriptGroupService.createGroup(req)));
    }

    @PutMapping("/group")
    @SaCheckPermission("scriptGroup:update")
    @Operation(summary = "修改分组")
    public R<Boolean> updateGroup(@Valid @RequestBody WxScriptGroupSaveReq req) {
        wxScriptGroupService.updateGroup(req);
        return R.success(true);
    }

    @DeleteMapping("/group/{id}")
    @SaCheckPermission("scriptGroup:delete")
    @Operation(summary = "删除分组", description = "组内仍有话术时拒绝删除")
    public R<Boolean> deleteGroup(@NotBlank @RequestParam("corpId") String corpId,
                                  @PathVariable("id") Long id) {
        wxScriptGroupService.deleteGroup(corpId, id);
        return R.success(true);
    }

    @GetMapping("/page")
    @Operation(summary = "话术分页", description = "groupId/keyword 可选过滤，keyword 匹配标题与文本内容")
    public R<IPage<WxScriptVo>> page(@ParameterObject Page<WxScript> page,
                                     @ParameterObject @Valid WxScriptPageQuery query) {
        return R.success(wxScriptService.page(page, query));
    }

    @GetMapping("/{id}")
    @Operation(summary = "话术详情", description = "content 已反序列化为多段内容")
    public R<WxScriptVo> detail(@NotBlank @RequestParam("corpId") String corpId,
                                @PathVariable("id") Long id) {
        return R.success(wxScriptService.detail(corpId, id));
    }

    @PostMapping
    @SaCheckPermission("script:add")
    @Operation(summary = "新建话术")
    public R<String> create(@Valid @RequestBody WxScriptSaveReq req) {
        return R.success(String.valueOf(wxScriptService.create(req)));
    }

    @PutMapping
    @SaCheckPermission("script:update")
    @Operation(summary = "修改话术", description = "content 多段整体覆盖")
    public R<Boolean> update(@Valid @RequestBody WxScriptSaveReq req) {
        wxScriptService.updateScript(req);
        return R.success(true);
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission("script:delete")
    @Operation(summary = "删除话术")
    public R<Boolean> delete(@NotBlank @RequestParam("corpId") String corpId,
                             @PathVariable("id") Long id) {
        wxScriptService.deleteScript(corpId, id);
        return R.success(true);
    }
}
