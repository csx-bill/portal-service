package com.bill.portal.mall.order.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.order.entity.MallOrder;
import com.bill.portal.mall.order.logistics.MallLogisticsService;
import com.bill.portal.mall.order.mapper.MallOrderMapper;
import com.bill.portal.mall.order.vo.LogisticsVo;
import com.bill.portal.mall.user.support.MallUserAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单物流轨迹接口
 */
@Tag(name = "商城-物流轨迹")
@RestController
@RequestMapping("/mall/order")
@RequiredArgsConstructor
public class MallOrderLogisticsController {

    private final MallOrderMapper orderMapper;
    private final MallLogisticsService logisticsService;

    @GetMapping("/{orderNo}/logistics")
    @SaCheckLogin
    @Operation(summary = "用户查看订单物流轨迹")
    public R<LogisticsVo> userLogistics(@PathVariable("orderNo") String orderNo) {
        Long userId = MallUserAuth.currentUserId();
        MallOrder order = orderMapper.selectOne(Wrappers.<MallOrder>lambdaQuery()
                .eq(MallOrder::getOrderNo, orderNo)
                .eq(MallOrder::getUserId, userId)
                .last("limit 1"), false);
        if (order == null) {
            throw new CheckedException("订单不存在");
        }
        return R.success(logisticsService.query(order));
    }

    @GetMapping("/admin/{orderNo}/logistics")
    @SaCheckPermission("order:list")
    @Operation(summary = "后台查看订单物流轨迹")
    public R<LogisticsVo> adminLogistics(@PathVariable("orderNo") String orderNo) {
        MallOrder order = orderMapper.selectOne(Wrappers.<MallOrder>lambdaQuery()
                .eq(MallOrder::getOrderNo, orderNo)
                .last("limit 1"), false);
        if (order == null) {
            throw new CheckedException("订单不存在");
        }
        return R.success(logisticsService.query(order));
    }
}
