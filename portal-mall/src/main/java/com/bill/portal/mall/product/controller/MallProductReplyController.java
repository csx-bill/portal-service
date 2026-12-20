package com.bill.portal.mall.product.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.product.entity.MallProductReply;
import com.bill.portal.mall.product.req.ProductReplyCommentReq;
import com.bill.portal.mall.product.req.ProductReplyPageQuery;
import com.bill.portal.mall.product.req.ProductReplyReq;
import com.bill.portal.mall.product.service.IMallProductReplyService;
import com.bill.portal.mall.product.vo.ProductReplyVo;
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
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品评论接口
 */
@Tag(name = "商城-商品评论")
@Validated
@RestController
@RequestMapping("/mall/product/reply")
@AllArgsConstructor
public class MallProductReplyController {

    private final IMallProductReplyService productReplyService;

    @GetMapping("/page")
    @SaCheckPermission("productReply:list")
    @Operation(summary = "评论分页", description = "nickname 用户名称，productSearch 商品名称，isReply 是否已回复，dateLimit 评论日期区间（yyyy-MM-dd,yyyy-MM-dd）")
    public R<IPage<ProductReplyVo>> page(@ParameterObject Page<MallProductReply> page,
                                         @ParameterObject ProductReplyPageQuery query) {
        return R.success(productReplyService.page(page, query));
    }

    @PostMapping
    @SaCheckPermission("productReply:add")
    @Operation(summary = "添加虚拟评论", description = "后台添加的虚拟评论：可指定昵称、头像、评论时间")
    public R<Boolean> virtualCreate(@Valid @RequestBody ProductReplyReq req) {
        productReplyService.virtualCreate(req);
        return R.success(true);
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission("productReply:delete")
    @Operation(summary = "删除评论")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        productReplyService.delete(id);
        return R.success(true);
    }

    @PutMapping("/{id}/comment")
    @SaCheckPermission("productReply:comment")
    @Operation(summary = "回复评论")
    public R<Boolean> comment(@PathVariable("id") Long id, @Valid @RequestBody ProductReplyCommentReq req) {
        productReplyService.comment(id, req);
        return R.success(true);
    }
}
