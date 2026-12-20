package com.bill.portal.mall.marketing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.marketing.entity.MallBargainUser;
import com.bill.portal.mall.marketing.vo.AppBargainDetailVo;
import com.bill.portal.mall.marketing.vo.AppBargainRecordVo;
import com.bill.portal.mall.marketing.vo.AppBargainVo;
import com.bill.portal.mall.marketing.vo.BargainOrderResult;

import java.util.List;

/**
 * 小程序砍价参与 Service
 */
public interface IMallBargainUserService extends IService<MallBargainUser> {

    List<AppBargainVo> appList(int limit);

    AppBargainDetailVo appDetail(Long bargainId, Long userId);

    AppBargainRecordVo start(Long userId, Long bargainId);

    AppBargainRecordVo help(Long helperUserId, Long recordId);

    AppBargainRecordVo myRecord(Long userId, Long bargainId);

    AppBargainRecordVo record(Long userId, Long recordId);

    AppBargainRecordVo recordForShare(Long recordId);

    BargainOrderResult validateForOrder(Long userId, Long recordId);

    void markOrdered(Long recordId, Long orderId);

    void releaseOrder(Long recordId, Long orderId);

    void deductStock(Long bargainId, Long activitySkuId, int num);

    void returnStock(Long bargainId, Long activitySkuId, int num);
}