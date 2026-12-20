package com.bill.portal.mall.finance.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.mall.finance.req.FinanceMonitorQuery;
import com.bill.portal.mall.finance.vo.FinanceMonitorVo;
import com.bill.portal.mall.user.entity.MallUserBill;

/**
 * 资金监控 Service
 */
public interface IMallFinanceMonitorService {

    /**
     * 全站余额账单分页
     */
    IPage<FinanceMonitorVo> page(Page<MallUserBill> page, FinanceMonitorQuery query);
}