package com.bill.portal.mall.finance.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.finance.entity.MallUserBrokerageRecord;
import com.bill.portal.mall.finance.req.BrokerageRecordQuery;
import com.bill.portal.mall.finance.vo.BrokerageRecordVo;

/**
 * 佣金流水 Service：生成 / 冻结 / 解冻 / 退款失效 / 管理端查询
 */
public interface IMallBrokerageService extends IService<MallUserBrokerageRecord> {

    /**
     * 订单支付成功后按分销设置生成两级佣金流水（status=1）；支付节点则立即冻结
     */
    void generateOnPay(Long orderId);

    /**
     * 到达分佣节点时把创建态流水置为冻结态（pay / receipt）
     */
    void freezeByNode(String orderNo, String node);

    /**
     * 订单退款：未完成（创建 / 冻结）的佣金置为失效
     */
    void invalidateByOrder(String orderNo);

    /**
     * 当前租户到期佣金解冻（佣金页 / 提现前调用，定时任务也复用）
     */
    void thawDueForCurrentTenant();

    /**
     * 佣金记录分页：默认只显示完成 / 提现申请中
     */
    IPage<BrokerageRecordVo> page(Page<MallUserBrokerageRecord> page, BrokerageRecordQuery query);

    /**
     * 商城用户本人佣金流水分页
     */
    IPage<MallUserBrokerageRecord> userPage(Long userId, Page<MallUserBrokerageRecord> page);
}