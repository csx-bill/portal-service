package com.bill.portal.mall.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.user.entity.MallUserAddress;
import com.bill.portal.mall.user.req.UserAddressReq;
import com.bill.portal.mall.user.service.IMallUserAddressService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 收货地址（商城用户侧，mall-mini 令牌；所有操作按 uid 校验归属）
 */
@Tag(name = "商城-收货地址")
@Validated
@RestController
@RequestMapping("/mall/user/address")
@AllArgsConstructor
public class MallUserAddressController {

    private final IMallUserAddressService addressService;

    @GetMapping("/list")
    @SaCheckLogin
    @Operation(summary = "地址列表", description = "默认地址在前，id 倒序")
    public R<List<MallUserAddress>> list() {
        return R.success(addressService.listByUser(MallUserAuth.currentUserId()));
    }

    @GetMapping("/{id:\\d+}")
    @SaCheckLogin
    @Operation(summary = "地址详情", description = "校验归属")
    public R<MallUserAddress> detail(@PathVariable("id") Long id) {
        return R.success(addressService.detail(MallUserAuth.currentUserId(), id));
    }

    @GetMapping("/default")
    @SaCheckLogin
    @Operation(summary = "默认地址", description = "没有默认地址时返回空")
    public R<MallUserAddress> defaultAddress() {
        return R.success(addressService.getDefault(MallUserAuth.currentUserId()));
    }

    @PostMapping
    @SaCheckLogin
    @Operation(summary = "新增 / 修改地址", description = "默认地址互斥；首条地址自动设为默认；返回地址ID")
    public R<String> save(@Valid @RequestBody UserAddressReq req) {
        return R.success(String.valueOf(addressService.save(MallUserAuth.currentUserId(), req)));
    }

    @DeleteMapping("/{id:\\d+}")
    @SaCheckLogin
    @Operation(summary = "删除地址", description = "逻辑删除，校验归属")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        addressService.delete(MallUserAuth.currentUserId(), id);
        return R.success(true);
    }

    @PutMapping("/{id}/default")
    @SaCheckLogin
    @Operation(summary = "设为默认地址", description = "互斥清掉旧默认")
    public R<Boolean> setDefault(@PathVariable("id") Long id) {
        addressService.setDefault(MallUserAuth.currentUserId(), id);
        return R.success(true);
    }
}