package com.bill.portal.mall.product.controller;

import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.product.service.IMallProductReplyService;
import com.bill.portal.mall.product.vo.AppProductReplySummaryVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序商品评论接口（匿名）
 */
@Tag(name = "商城-小程序商品评论")
@RestController
@RequestMapping("/mall/app/public/product/reply")
@AllArgsConstructor
public class MallAppProductReplyController {

    private final IMallProductReplyService productReplyService;

    @GetMapping
    @Operation(summary = "商品评论", description = "评价总数、好评率与最新评论；limit 默认 10，最大 20")
    public R<AppProductReplySummaryVo> list(@RequestParam("productId") Long productId,
                                            @RequestParam(value = "limit", required = false) Integer limit) {
        return R.success(productReplyService.appList(productId, limit));
    }
}
