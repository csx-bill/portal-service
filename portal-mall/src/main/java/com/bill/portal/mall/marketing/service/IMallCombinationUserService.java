package com.bill.portal.mall.marketing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.marketing.entity.MallCombinationTeam;
import com.bill.portal.mall.marketing.vo.AppCombinationDetailVo;
import com.bill.portal.mall.marketing.vo.AppCombinationTeamVo;
import com.bill.portal.mall.marketing.vo.AppCombinationVo;
import com.bill.portal.mall.marketing.vo.CombinationOrderResult;

import java.util.List;

/**
 * 小程序拼团参与 Service
 */
public interface IMallCombinationUserService extends IService<MallCombinationTeam> {

    List<AppCombinationVo> appList(int limit);

    AppCombinationDetailVo appDetail(Long combinationId, Long userId);

    AppCombinationTeamVo createTeam(Long userId, Long combinationId);

    List<AppCombinationTeamVo> teams(Long combinationId);

    AppCombinationTeamVo team(Long teamId);

    CombinationOrderResult validateForOrder(Long userId, Long combinationId,
                                            Long activitySkuId, Long teamId, int num);

    void onOrderPaid(Long orderId, Long userId, Long combinationId, Long teamId);

    void onOrderRefund(Long orderId);

    void deductStock(Long combinationId, Long activitySkuId, int num);

    void returnStock(Long combinationId, Long activitySkuId, int num);
}