package com.bill.portal.mall.decorate.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.decorate.entity.MallDecorateTheme;
import com.bill.portal.mall.decorate.req.DecorateThemeCreateReq;
import com.bill.portal.mall.decorate.req.DecorateThemeImportReq;
import com.bill.portal.mall.decorate.req.DecorateThemeInfoReq;
import com.bill.portal.mall.decorate.req.DecorateThemePageFromReq;
import com.bill.portal.mall.decorate.req.DecorateThemePageImageReq;
import com.bill.portal.mall.decorate.req.DecorateThemePageQuery;
import com.bill.portal.mall.decorate.req.DecorateThemePageSaveReq;
import com.bill.portal.mall.decorate.service.IMallDecorateThemeService;
import com.bill.portal.mall.decorate.vo.DecorateThemeExportVo;
import com.bill.portal.mall.decorate.vo.DecorateThemePageVo;
import com.bill.portal.mall.decorate.vo.DecorateThemeVo;
import com.bill.portal.mall.decorate.vo.DecorateUsingThemeVo;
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
 * 装修主题接口：商城主题、我的主题、专题页面共用，页面数据以 JSON 原文整体保存
 */
@Tag(name = "商城-装修主题")
@Validated
@RestController
@RequestMapping("/mall/decorate/theme")
@AllArgsConstructor
public class MallDecorateThemeController {


    private final IMallDecorateThemeService themeService;

    @GetMapping("/page")
    @SaCheckPermission(value = {"myTheme:list", "microPage:list"}, mode = SaMode.OR)
    @Operation(summary = "主题分页", description = "pageType：theme 我的主题（默认），micro 专题页面；按名称模糊搜索")
    public R<IPage<DecorateThemeVo>> page(@ParameterObject Page<MallDecorateTheme> page,
                                          @ParameterObject DecorateThemePageQuery query) {
        return R.success(themeService.page(page, query));
    }

    @GetMapping("/using")
    @SaCheckPermission("mallTheme:list")
    @Operation(summary = "当前使用的商城主题", description = "附四个页面的封面、上次修改、来源主题与主题风格；租户还没有主题时初始化内置默认主题")
    public R<DecorateUsingThemeVo> using() {
        return R.success(themeService.using());
    }

    @GetMapping("/{id:\\d+}")
    @SaCheckPermission(value = {"mallTheme:list", "myTheme:list", "microPage:list"}, mode = SaMode.OR)
    @Operation(summary = "主题详情")
    public R<DecorateThemeVo> info(@PathVariable("id") Long id) {
        return R.success(themeService.info(id));
    }

    @GetMapping("/{id:\\d+}/page")
    @SaCheckPermission(value = {"mallTheme:list", "myTheme:list", "microPage:list"}, mode = SaMode.OR)
    @Operation(summary = "主题的某个页面", description = "type：home 商城首页（默认），category 商品分类页，detail 商品详情页，user 个人中心页，theme 主题风格；data 为 JSON 原文")
    public R<DecorateThemePageVo> page(@PathVariable("id") Long id,
                                       @RequestParam(value = "type", required = false) String type) {
        return R.success(themeService.page(id, type));
    }

    @PostMapping
    @SaCheckPermission(value = {"myTheme:add", "microPage:add"}, mode = SaMode.OR)
    @Operation(summary = "新增主题", description = "可带 sourceThemeId 整套复制另一个主题的页面，返回主题ID")
    public R<String> create(@Valid @RequestBody DecorateThemeCreateReq req) {
        return R.success(String.valueOf(themeService.create(req)));
    }

    @PutMapping("/{id}")
    @SaCheckPermission(value = {"mallTheme:edit", "myTheme:edit", "microPage:edit"}, mode = SaMode.OR)
    @Operation(summary = "修改主题名称、简介")
    public R<Boolean> updateInfo(@PathVariable("id") Long id, @Valid @RequestBody DecorateThemeInfoReq req) {
        themeService.updateInfo(id, req);
        return R.success(true);
    }

    @PostMapping("/page")
    @SaCheckPermission(value = {"myTheme:edit", "microPage:edit"}, mode = SaMode.OR)
    @Operation(summary = "另存模版", description = "新建主题并保存这一页（可带 sourceThemeId 先复制模板主题），返回新主题ID")
    public R<String> saveAsNew(@Valid @RequestBody DecorateThemePageSaveReq req) {
        req.setId(null);
        return R.success(String.valueOf(themeService.savePage(req)));
    }

    @PutMapping("/{id}/page")
    @SaCheckPermission(value = {"mallTheme:edit", "myTheme:edit", "microPage:edit"}, mode = SaMode.OR)
    @Operation(summary = "保存主题的某个页面", description = "data 为 JSON 对象原文，整体保存；微页面只有 home")
    public R<String> savePage(@PathVariable("id") Long id, @Valid @RequestBody DecorateThemePageSaveReq req) {
        req.setId(id);
        return R.success(String.valueOf(themeService.savePage(req)));
    }

    @PutMapping("/{id}/page/image")
    @SaCheckPermission(value = {"mallTheme:edit", "myTheme:edit", "microPage:edit"}, mode = SaMode.OR)
    @Operation(summary = "保存页面封面", description = "image 传空表示清除封面")
    public R<Boolean> savePageImage(@PathVariable("id") Long id, @Valid @RequestBody DecorateThemePageImageReq req) {
        themeService.savePageImage(id, req);
        return R.success(true);
    }

    @PutMapping("/{id}/use")
    @SaCheckPermission("myTheme:use")
    @Operation(summary = "使用主题", description = "切换当前使用的商城主题")
    public R<Boolean> use(@PathVariable("id") Long id) {
        themeService.use(id);
        return R.success(true);
    }

    @PutMapping("/{id}/page/from")
    @SaCheckPermission("mallTheme:replace")
    @Operation(summary = "单页更换", description = "把来源主题的同一页面复制到该主题，页面记为取自来源主题")
    public R<Boolean> usePageFrom(@PathVariable("id") Long id, @Valid @RequestBody DecorateThemePageFromReq req) {
        themeService.usePageFrom(id, req);
        return R.success(true);
    }

    @PutMapping("/{id}/restore")
    @SaCheckPermission("mallTheme:restore")
    @Operation(summary = "还原主题", description = "各页面重置为内置默认模板")
    public R<Boolean> restore(@PathVariable("id") Long id) {
        themeService.restore(id);
        return R.success(true);
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission(value = {"myTheme:delete", "microPage:delete"}, mode = SaMode.OR)
    @Operation(summary = "删除主题", description = "系统内置的、使用中的主题不能删除")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        themeService.delete(id);
        return R.success(true);
    }

    @GetMapping("/{id}/export")
    @SaCheckPermission("myTheme:export")
    @Operation(summary = "导出主题", description = "返回名称、简介与全部页面数据，与导入结构一致")
    public R<DecorateThemeExportVo> export(@PathVariable("id") Long id) {
        return R.success(themeService.export(id));
    }

    @PostMapping("/import")
    @SaCheckPermission("myTheme:import")
    @Operation(summary = "导入主题", description = "结构与导出一致，返回新主题ID")
    public R<String> importTheme(@Valid @RequestBody DecorateThemeImportReq req) {
        return R.success(String.valueOf(themeService.importTheme(req)));
    }
}
