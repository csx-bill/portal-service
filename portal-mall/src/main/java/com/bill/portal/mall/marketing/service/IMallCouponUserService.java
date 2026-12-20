package com.bill.portal.mall.marketing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.marketing.entity.MallCouponUser;
import com.bill.portal.mall.marketing.vo.AppCouponVo;
import com.bill.portal.mall.marketing.vo.CouponUseResult;
import com.bill.portal.mall.marketing.vo.UserCouponVo;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户优惠券 Service
 */
public interface IMallCouponUserService extends IService<MallCouponUser> {

    /**
     * 可领取优惠券
     *
     * @param limit  数量
     * @param userId 当前用户，匿名时为空
     */
    List<AppCouponVo> listAvailable(int limit, Long userId);

    /**
     * 按指定 ID 读取优惠券（装修组件指定优惠券用；仅返回启用中的手动领取券）
     */
    List<AppCouponVo> listByIds(List<Long> ids, Long userId);

    /**
     * 新用户注册后自动发放启用中的新人券（type = 2），幂等：已领取过的不再发
     */
    void grantNewUserCoupons(Long userId);

    /**
     * 领取优惠券，每人每券限领一张
     */
    Long receive(Long userId, Long couponId);

    /**
     * 我的优惠券
     *
     * @param status 0 未使用，1 已使用，2 已过期，空为全部
     */
    List<UserCouponVo> my(Long userId, Integer status);

    /**
     * 结算页可用券（含不可用原因）
     */
    List<UserCouponVo> listForOrder(Long userId, List<Long> productIds, List<String> cateIds,
                                    BigDecimal proTotal);

    /**
     * 校验并计算下单选券抵扣
     */
    CouponUseResult validateForOrder(Long userId, Long couponId, List<Long> productIds,
                                     List<String> cateIds, BigDecimal proTotal);

    /**
     * 下单锁定优惠券
     */
    void markUsed(Long userId, Long couponId, Long orderId);

    /**
     * 取消 / 退款后按订单返还优惠券
     */
    void returnByOrder(Long orderId);
}