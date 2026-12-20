package com.bill.portal.mall.product.controller;

import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.product.service.IMallSearchHotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 小程序搜索公开接口
 */
@Tag(name = "商城-小程序搜索")
@RestController
@RequestMapping("/mall/app/public/search")
@RequiredArgsConstructor
public class MallAppSearchController {

    private final IMallSearchHotService searchHotService;

    @GetMapping("/hot")
    @Operation(summary = "搜索热词")
    public R<List<String>> hot(@RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit) {
        return R.success(searchHotService.activeKeywords(limit == null ? 10 : limit));
    }
}
