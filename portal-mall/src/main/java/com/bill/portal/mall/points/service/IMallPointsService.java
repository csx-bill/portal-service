package com.bill.portal.mall.points.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.points.entity.MallPointsGoods;
import com.bill.portal.mall.points.entity.MallPointsRecord;
import com.bill.portal.mall.points.req.PointsGoodsSaveReq;
import com.bill.portal.mall.points.req.PointsRuleSaveReq;
import com.bill.portal.mall.points.vo.AppPointsGoodsVo;
import com.bill.portal.mall.points.vo.AppPointsHomeVo;
import com.bill.portal.mall.points.vo.PointsExchangeResult;
import com.bill.portal.mall.points.vo.PointsLogVo;
import com.bill.portal.mall.points.vo.PointsRecordVo;
import com.bill.portal.mall.points.vo.PointsRuleVo;
import com.bill.portal.mall.points.vo.PointsSignVo;
import com.bill.portal.mall.points.vo.PointsSummaryVo;

import java.math.BigDecimal;
import java.util.List;

/**
 * 积分商城 Service
 */
public interface IMallPointsService extends IService<MallPointsGoods> {

    PointsRuleVo rule();

    void saveRule(PointsRuleSaveReq req);

    AppPointsHomeVo home();

    AppPointsGoodsVo goodsDetail(Long id);

    PointsSummaryVo summary(Long userId);

    List<PointsLogVo> logs(Long userId);

    PointsSignVo signInfo(Long userId);

    PointsSignVo sign(Long userId);

    IPage<MallPointsGoods> adminGoodsPage(Page<MallPointsGoods> page, String keywords, Boolean status);

    Long saveGoods(PointsGoodsSaveReq req);

    void updateGoods(PointsGoodsSaveReq req);

    void updateGoodsStatus(Long id, Boolean status);

    void addStock(Long id, Integer num);

    void deleteGoods(Long id);

    IPage<PointsRecordVo> adminRecordPage(Page<MallPointsRecord> page);

    void adjust(Long userId, Integer change, String remark);

    PointsExchangeResult validateForOrder(Long userId, Long goodsId, int num);

    void deductForOrder(Long userId, PointsExchangeResult result, Long orderId, String orderNo);

    void cancelOrder(Long orderId);

    void refundOrder(Long orderId);

    void awardForOrder(Long orderId, Long userId, BigDecimal payPrice, Integer orderType);

    /** 下单积分抵扣：扣减用户积分并写流水；同一订单幂等 */
    void deductPointsForOrder(Long userId, int points, Long orderId, String orderNo);

    /** 取消 / 退款返还下单抵扣的积分；同一订单幂等 */
    void returnPointsForOrder(Long orderId);
}