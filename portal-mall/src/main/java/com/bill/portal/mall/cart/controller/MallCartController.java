package com.bill.portal.mall.cart.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.cart.req.CartSaveReq;
import com.bill.portal.mall.cart.service.IMallCartService;
import com.bill.portal.mall.cart.vo.CartVo;
import com.bill.portal.mall.user.support.MallUserAuth;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 购物车（商城用户侧，mall-mini 令牌）
 */
@Tag(name = "商城-购物车")
@Validated
@RestController
@RequestMapping("/mall/cart")
@AllArgsConstructor
public class MallCartController {

    private final IMallCartService cartService;

    @GetMapping("/list")
    @SaCheckLogin
    @Operation(summary = "购物车列表", description = "isValid 过滤有效 / 失效；有效性实时计算")
    public R<List<CartVo>> list(@RequestParam(value = "isValid", required = false) Boolean isValid) {
        return R.success(cartService.listByUser(MallUserAuth.currentUserId(), isValid));
    }

    @PostMapping
    @SaCheckLogin
    @Operation(summary = "加入购物车", description = "同 SKU 合并数量（合计不超过 99）")
    public R<String> add(@Valid @RequestBody CartSaveReq req) {
        return R.success(String.valueOf(cartService.add(MallUserAuth.currentUserId(), req)));
    }

    @DeleteMapping
    @SaCheckLogin
    @Operation(summary = "批量删除", description = "只删除属于当前用户的购物车行")
    public R<Boolean> delete(@RequestParam("ids") List<Long> ids) {
        cartService.delete(MallUserAuth.currentUserId(), ids);
        return R.success(true);
    }

    @PutMapping("/{id:\\d+}/num")
    @SaCheckLogin
    @Operation(summary = "修改数量", description = "1-99，校验归属")
    public R<Boolean> updateNum(@PathVariable("id") Long id,
                                @RequestParam("number") Integer number) {
        cartService.updateNum(MallUserAuth.currentUserId(), id, number);
        return R.success(true);
    }

    @GetMapping("/count")
    @SaCheckLogin
    @Operation(summary = "数量统计", description = "type=total 行数 / sum 数量合计（仅有效行）")
    public R<Integer> count(@RequestParam(value = "type", defaultValue = "total") String type) {
        return R.success(cartService.count(MallUserAuth.currentUserId(), type));
    }
}