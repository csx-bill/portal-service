package com.bill.portal.mall.finance.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.finance.entity.MallUserExtract;
import com.bill.portal.mall.finance.req.WithdrawAuditReq;
import com.bill.portal.mall.finance.req.WithdrawPageQuery;
import com.bill.portal.mall.finance.req.WithdrawUpdateReq;
import com.bill.portal.mall.finance.service.IMallUserExtractService;
import com.bill.portal.mall.finance.vo.WithdrawBalanceVo;
import com.bill.portal.mall.finance.vo.WithdrawVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 财务-提现记录（管理端）
 */
@Tag(name = "商城-财务提现记录")
@Validated
@RestController
@RequestMapping("/mall/finance/withdraw")
@AllArgsConstructor
public class FinanceWithdrawController {

    private final IMallUserExtractService extractService;

    @GetMapping("/page")
    @SaCheckPermission("finance:withdraw:list")
    @Operation(summary = "提现分页", description = "用户 / 状态 / 方式 / 日期 / 收款信息关键字筛选")
    public R<IPage<WithdrawVo>> page(@ParameterObject Page<MallUserExtract> page,
                                     @ParameterObject WithdrawPageQuery query) {
        return R.success(extractService.page(page, query));
    }

    @GetMapping("/balance")
    @SaCheckPermission("finance:withdraw:balance")
    @Operation(summary = "提现统计", description = "已提现 / 待提现 / 佣金总额 / 未提现，口径与参考一致")
    public R<WithdrawBalanceVo> balance(
            @RequestParam(value = "dateLimit", required = false) String dateLimit) {
        return R.success(extractService.balance(dateLimit));
    }

    @PutMapping("/{id:\\d+}")
    @SaCheckPermission("finance:withdraw:update")
    @Operation(summary = "修改收款信息", description = "已提现记录不可修改；金额不可改")
    public R<Boolean> update(@PathVariable("id") Long id,
                             @Valid @RequestBody WithdrawUpdateReq req) {
        extractService.update(id, req);
        return R.success(true);
    }

    @PostMapping("/{id:\\d+}/audit")
    @SaCheckPermission("finance:withdraw:audit")
    @Operation(summary = "提现审核", description = "1 通过；-1 拒绝并返还佣金，须填原因")
    public R<Boolean> audit(@PathVariable("id") Long id,
                            @Valid @RequestBody WithdrawAuditReq req) {
        extractService.audit(id, req);
        return R.success(true);
    }
}