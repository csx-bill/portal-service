package com.bill.portal.mall.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.user.entity.MallUserGrowthLog;
import com.bill.portal.mall.user.vo.UserLevelInfoVo;

import java.math.BigDecimal;

/**
 * 用户成长值 Service
 */
public interface IMallUserGrowthService extends IService<MallUserGrowthLog> {

    void awardForOrder(Long orderId, Long userId, BigDecimal payPrice, Integer orderType);

    void deductForRefund(Long orderId);

    void adjust(Long userId, int change, String remark);

    UserLevelInfoVo info(Long userId);

    IPage<MallUserGrowthLog> logs(Long userId, Page<MallUserGrowthLog> page);
}
