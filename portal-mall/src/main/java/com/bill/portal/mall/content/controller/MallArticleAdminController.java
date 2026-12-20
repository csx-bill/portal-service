package com.bill.portal.mall.content.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.content.entity.MallArticle;
import com.bill.portal.mall.content.req.ArticleSaveReq;
import com.bill.portal.mall.content.service.IMallArticleService;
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
 * 文章资讯管理端接口
 */
@Tag(name = "商城-文章资讯管理")
@Validated
@RestController
@RequestMapping("/mall/article")
@AllArgsConstructor
public class MallArticleAdminController {

    private final IMallArticleService articleService;

    @GetMapping("/page")
    @SaCheckPermission("article:list")
    @Operation(summary = "文章分页", description = "title 标题模糊，status 发布状态")
    public R<IPage<MallArticle>> page(@ParameterObject Page<MallArticle> page,
                                      @RequestParam(value = "title", required = false) String title,
                                      @RequestParam(value = "status", required = false) Boolean status) {
        return R.success(articleService.adminPage(page, title, status));
    }

    @GetMapping("/{id:\\d+}")
    @SaCheckPermission("article:list")
    @Operation(summary = "文章详情")
    public R<MallArticle> detail(@PathVariable("id") Long id) {
        MallArticle article = articleService.getById(id);
        return R.success(article);
    }

    @PostMapping
    @SaCheckPermission("article:add")
    @Operation(summary = "新增文章")
    public R<String> create(@Valid @RequestBody ArticleSaveReq req) {
        return R.success(String.valueOf(articleService.create(req)));
    }

    @PutMapping("/{id:\\d+}")
    @SaCheckPermission("article:update")
    @Operation(summary = "修改文章")
    public R<Boolean> update(@PathVariable("id") Long id,
                             @Valid @RequestBody ArticleSaveReq req) {
        articleService.update(id, req);
        return R.success(true);
    }

    @DeleteMapping("/{id:\\d+}")
    @SaCheckPermission("article:delete")
    @Operation(summary = "删除文章")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        articleService.delete(id);
        return R.success(true);
    }
}
