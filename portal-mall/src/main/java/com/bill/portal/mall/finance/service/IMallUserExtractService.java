package com.bill.portal.mall.finance.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.finance.entity.MallUserExtract;
import com.bill.portal.mall.finance.req.WithdrawApplyReq;
import com.bill.portal.mall.finance.req.WithdrawAuditReq;
import com.bill.portal.mall.finance.req.WithdrawPageQuery;
import com.bill.portal.mall.finance.req.WithdrawUpdateReq;
import com.bill.portal.mall.finance.vo.WithdrawBalanceVo;
import com.bill.portal.mall.finance.vo.WithdrawConfigVo;
import com.bill.portal.mall.finance.vo.WithdrawVo;

/**
 * 提现申请 Service
 */
public interface IMallUserExtractService extends IService<MallUserExtract> {

    /**
     * 用户提现配置：分销开关、可提现佣金、最低提现金额、可提现银行
     */
    WithdrawConfigVo config(Long userId);

    /**
     * 用户申请提现：扣减佣金并写提现申请与扣减流水
     */
    Long apply(Long userId, WithdrawApplyReq req);

    /**
     * 管理端提现分页
     */
    IPage<WithdrawVo> page(Page<MallUserExtract> page, WithdrawPageQuery query);

    /**
     * 提现统计
     */
    WithdrawBalanceVo balance(String dateLimit);

    /**
     * 修改收款信息（已提现记录不允许修改，金额不可改）
     */
    void update(Long id, WithdrawUpdateReq req);

    /**
     * 审核：通过 / 拒绝（拒绝返还佣金）
     */
    void audit(Long id, WithdrawAuditReq req);
}