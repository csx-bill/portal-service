package com.bill.portal.mall.finance.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.finance.req.FinanceMonitorQuery;
import com.bill.portal.mall.finance.service.IMallFinanceMonitorService;
import com.bill.portal.mall.finance.vo.FinanceMonitorVo;
import com.bill.portal.mall.user.entity.MallUserBill;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 财务-资金监控（全站余额账单）
 */
@Tag(name = "商城-财务资金监控")
@Validated
@RestController
@RequestMapping("/mall/finance/monitor")
@AllArgsConstructor
public class FinanceMonitorController {

    private final IMallFinanceMonitorService monitorService;

    @GetMapping("/page")
    @SaCheckPermission("finance:monitor:list")
    @Operation(summary = "资金监控分页", description = "用户 / 创建时间 / 明细类型筛选，收支方向由账单类型推导")
    public R<IPage<FinanceMonitorVo>> page(@ParameterObject Page<MallUserBill> page,
                                           @ParameterObject FinanceMonitorQuery query) {
        return R.success(monitorService.page(page, query));
    }
}