package com.bill.portal.mall.finance.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.finance.entity.MallUserBrokerageRecord;
import com.bill.portal.mall.finance.req.BrokerageRecordQuery;
import com.bill.portal.mall.finance.service.IMallBrokerageService;
import com.bill.portal.mall.finance.vo.BrokerageRecordVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 财务-佣金记录
 */
@Tag(name = "商城-财务佣金记录")
@Validated
@RestController
@RequestMapping("/mall/finance/brokerage")
@AllArgsConstructor
public class FinanceBrokerageController {

    private final IMallBrokerageService brokerageService;

    @GetMapping("/page")
    @SaCheckPermission("finance:brokerage:list")
    @Operation(summary = "佣金记录分页", description = "类型 1-5 筛选，默认只显示完成 / 提现申请中；含用户昵称")
    public R<IPage<BrokerageRecordVo>> page(@ParameterObject Page<MallUserBrokerageRecord> page,
                                            @ParameterObject BrokerageRecordQuery query) {
        brokerageService.thawDueForCurrentTenant();
        return R.success(brokerageService.page(page, query));
    }
}