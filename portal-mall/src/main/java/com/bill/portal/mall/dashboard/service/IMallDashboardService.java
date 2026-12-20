package com.bill.portal.mall.dashboard.service;

import com.bill.portal.mall.dashboard.vo.DashboardRankVo;
import com.bill.portal.mall.dashboard.vo.DashboardSummaryVo;
import com.bill.portal.mall.dashboard.vo.DashboardTrendVo;

import java.util.List;

/**
 * 后台数据看板 Service
 */
public interface IMallDashboardService {

    DashboardSummaryVo summary();

    DashboardTrendVo trend(int days);

    List<DashboardRankVo> productRank(int limit);
}
