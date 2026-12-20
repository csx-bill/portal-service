package com.bill.portal.mall.content.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.content.entity.MallArticle;
import com.bill.portal.mall.content.service.IMallArticleService;
import com.bill.portal.mall.content.vo.AppArticleVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序文章资讯接口（匿名）
 */
@Tag(name = "商城-小程序文章资讯")
@RestController
@RequestMapping("/mall/app/public/article")
@AllArgsConstructor
public class MallAppArticleController {

    private final IMallArticleService articleService;

    @GetMapping("/page")
    @Operation(summary = "文章分页", description = "仅返回已发布且到发布时间的文章")
    public R<IPage<AppArticleVo>> page(@ParameterObject Page<MallArticle> page,
                                       @RequestParam(value = "keywords", required = false) String keywords,
                                       @RequestParam(value = "sort", required = false) String sort,
                                       @RequestParam(value = "order", required = false) String order) {
        return R.success(articleService.appPage(page, keywords, sort, order));
    }

    @GetMapping("/{id:\\d+}")
    @Operation(summary = "文章详情")
    public R<MallArticle> detail(@PathVariable("id") Long id) {
        return R.success(articleService.appDetail(id));
    }
}
