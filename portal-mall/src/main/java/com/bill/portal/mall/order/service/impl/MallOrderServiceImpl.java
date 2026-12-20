package com.bill.portal.mall.order.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.common.core.tenant.TenantBroker;
import com.bill.portal.mall.cart.entity.MallCart;
import com.bill.portal.mall.cart.mapper.MallCartMapper;
import com.bill.portal.mall.cart.service.IMallCartService;
import com.bill.portal.mall.finance.service.IMallBrokerageService;
import com.bill.portal.mall.marketing.entity.MallFullReduction;
import com.bill.portal.mall.marketing.entity.MallMarketingAttrValue;
import com.bill.portal.mall.marketing.entity.MallSeckill;
import com.bill.portal.mall.marketing.entity.MallSeckillTime;
import com.bill.portal.mall.marketing.mapper.MallMarketingAttrValueMapper;
import com.bill.portal.mall.marketing.service.IMallBargainUserService;
import com.bill.portal.mall.marketing.service.IMallCombinationUserService;
import com.bill.portal.mall.marketing.service.IMallCouponUserService;
import com.bill.portal.mall.marketing.service.IMallFullReductionService;
import com.bill.portal.mall.marketing.service.IMallSeckillService;
import com.bill.portal.mall.marketing.service.IMallSeckillTimeService;
import com.bill.portal.mall.marketing.vo.BargainOrderResult;
import com.bill.portal.mall.marketing.vo.CombinationOrderResult;
import com.bill.portal.mall.marketing.vo.CouponUseResult;
import com.bill.portal.mall.marketing.vo.UserCouponVo;
import com.bill.portal.mall.points.service.IMallPointsService;
import com.bill.portal.mall.points.vo.PointsExchangeResult;
import com.bill.portal.mall.points.vo.PointsRuleVo;
import com.bill.portal.mall.order.dto.OrderItemDraft;
import com.bill.portal.mall.order.dto.OrderRefundItem;
import com.bill.portal.mall.order.dto.PreOrderCache;
import com.bill.portal.mall.order.dto.PreOrderLine;
import com.bill.portal.mall.order.entity.MallOrder;
import com.bill.portal.mall.order.entity.MallOrderInfo;
import com.bill.portal.mall.order.entity.MallOrderStatus;
import com.bill.portal.mall.order.mapper.MallOrderInfoMapper;
import com.bill.portal.mall.order.mapper.MallOrderMapper;
import com.bill.portal.mall.order.mapper.MallOrderStatusMapper;
import com.bill.portal.mall.order.req.AdminOrderPageQuery;
import com.bill.portal.mall.order.req.OrderComputedReq;
import com.bill.portal.mall.order.req.OrderCreateReq;
import com.bill.portal.mall.order.req.OrderPreReq;
import com.bill.portal.mall.order.req.OrderPriceReq;
import com.bill.portal.mall.order.req.OrderRefundApplyReq;
import com.bill.portal.mall.order.req.OrderRefundReq;
import com.bill.portal.mall.order.req.OrderRefuseReq;
import com.bill.portal.mall.order.req.OrderSendReq;
import com.bill.portal.mall.order.req.OrderTrackingReq;
import com.bill.portal.mall.order.service.IMallOrderService;
import com.bill.portal.mall.order.support.MallFreightCalculator;
import com.bill.portal.mall.order.vo.OrderComputedVo;
import com.bill.portal.mall.order.vo.OrderCountVo;
import com.bill.portal.mall.order.vo.OrderItemVo;
import com.bill.portal.mall.order.vo.OrderLogVo;
import com.bill.portal.mall.order.vo.OrderPayVo;
import com.bill.portal.mall.order.vo.OrderPreVo;
import com.bill.portal.mall.order.vo.OrderStatusVo;
import com.bill.portal.mall.order.vo.OrderVo;
import com.bill.portal.mall.order.vo.UserOrderCountVo;
import com.bill.portal.mall.pay.service.MallWechatPayService;
import com.bill.portal.mall.pay.service.MallWxSubscribeService;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.entity.MallProductAttrValue;
import com.bill.portal.mall.product.entity.MallProductReply;
import com.bill.portal.mall.product.mapper.MallProductAttrValueMapper;
import com.bill.portal.mall.product.mapper.MallProductMapper;
import com.bill.portal.mall.product.mapper.MallProductReplyMapper;
import com.bill.portal.mall.product.service.IMallProductAttrValueService;
import com.bill.portal.mall.product.service.IMallProductService;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.entity.MallUserAddress;
import com.bill.portal.mall.user.entity.MallUserBill;
import com.bill.portal.mall.user.entity.MallUserLevel;
import com.bill.portal.mall.user.mapper.MallUserBillMapper;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import com.bill.portal.mall.user.service.IMallUserAddressService;
import com.bill.portal.mall.user.service.IMallUserGrowthService;
import com.bill.portal.mall.user.service.IMallUserLevelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 订单 Service 实现
 * <p>
 * 预下单把商品行引用缓存到 Redis 60 分钟，金额始终按实时商品数据计算；
 * 下单扣库存使用 SKU 版本乐观锁 + 库存守卫，商品级汇总库存同步扣减；
 * 余额支付、余额退款都写 mall_user_bill 台账。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallOrderServiceImpl extends ServiceImpl<MallOrderMapper, MallOrder>
        implements IMallOrderService {

    private static final String PRE_ORDER_KEY = "mall:pre:order:";
    private static final Duration PRE_ORDER_TTL = Duration.ofMinutes(60);

    private static final String TYPE_CART = "cart";
    private static final String TYPE_BUY_NOW = "buyNow";
    private static final String TYPE_SECKILL = "seckill";
    private static final String TYPE_BARGAIN = "bargain";
    private static final String TYPE_COMBINATION = "combination";
    private static final String TYPE_POINTS = "points";

    private static final String PAY_TYPE_YUE = "yue";
    private static final String PAY_TYPE_WEIXIN = "weixin";

    private static final String BILL_TYPE_ORDER = "pay_order";
    private static final String BILL_TYPE_REFUND = "pay_product_refund";

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1\\d{10}$");

    private static final DateTimeFormatter ORDER_NO_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final MallOrderInfoMapper orderInfoMapper;
    private final MallOrderStatusMapper orderStatusMapper;
    private final MallCartMapper cartMapper;
    private final MallProductMapper productMapper;
    private final MallProductAttrValueMapper attrValueMapper;
    private final MallProductReplyMapper productReplyMapper;
    private final MallMarketingAttrValueMapper marketingSkuMapper;
    private final MallUserMapper userMapper;
    private final MallUserBillMapper billMapper;

    private final IMallCartService cartService;
    private final IMallProductService productService;
    private final IMallProductAttrValueService attrValueService;
    private final IMallUserAddressService addressService;
    private final IMallUserGrowthService growthService;
    private final IMallUserLevelService levelService;
    private final IMallCouponUserService couponUserService;
    private final IMallFullReductionService fullReductionService;
    private final IMallSeckillService seckillService;
    private final IMallSeckillTimeService seckillTimeService;
    private final IMallBargainUserService bargainUserService;
    private final IMallCombinationUserService combinationUserService;
    private final IMallPointsService pointsService;
    private final MallFreightCalculator freightCalculator;
    private final IMallBrokerageService brokerageService;
    private final MallWechatPayService wechatPayService;
    private final MallWxSubscribeService subscribeService;
    private final StringRedisTemplate redis;

    // ==================== 用户侧 ====================

    @Override
    public OrderPreVo pre(Long userId, OrderPreReq req) {
        List<PreOrderLine> lines = preLines(userId, req);
        List<OrderItemDraft> items = loadItems(userId, lines);
        String preOrderNo = UUID.randomUUID().toString().replace("-", "");
        PreOrderCache cache = new PreOrderCache();
        String type = TYPE_CART.equals(req.getType()) ? TYPE_CART
                : (TYPE_SECKILL.equals(req.getType()) ? TYPE_SECKILL
                : (TYPE_BARGAIN.equals(req.getType()) ? TYPE_BARGAIN
                : (TYPE_COMBINATION.equals(req.getType()) ? TYPE_COMBINATION
                : (TYPE_POINTS.equals(req.getType()) ? TYPE_POINTS : TYPE_BUY_NOW))));
        cache.setType(type);
        cache.setCartIds(TYPE_CART.equals(type)
                ? new ArrayList<>(req.getCartIds()) : null);
        cache.setLines(lines);
        redis.opsForValue().set(preKey(userId, preOrderNo), JSONUtil.toJsonStr(cache), PRE_ORDER_TTL);
        return buildPreVo(userId, preOrderNo, items);
    }

    @Override
    public OrderPreVo preInfo(Long userId, String preOrderNo) {
        PreOrderCache cache = requireCache(userId, preOrderNo);
        return buildPreVo(userId, preOrderNo, loadItems(userId, cache.getLines()));
    }

    @Override
    public OrderComputedVo computed(Long userId, OrderComputedReq req) {
        PreOrderCache cache = requireCache(userId, req.getPreOrderNo());
        if (isActivityType(cache.getType()) && req.getCouponId() != null) {
            throw new CheckedException("营销活动订单不能使用优惠券");
        }
        MallUserAddress address = addressService.detail(userId, req.getAddressId());
        List<OrderItemDraft> items = loadItems(userId, cache.getLines());
        Amounts base = totalize(items, address.getCityId());
        FullReductionMatch fullReduction = matchFullReduction(items, base.proTotalPrice());
        BigDecimal couponDiscount = BigDecimal.ZERO;
        if (req.getCouponId() != null) {
            CouponUseResult coupon = couponUserService.validateForOrder(userId, req.getCouponId(),
                    itemProductIds(items), itemCateIds(items), base.proTotalPrice());
            couponDiscount = coupon.getDiscount();
        }
        Amounts beforePoints = totalize(items, address.getCityId(), couponDiscount,
                fullReduction == null ? BigDecimal.ZERO : fullReduction.discount());
        BigDecimal pointsEligible = beforePoints.proTotalPrice()
                .subtract(beforePoints.couponPrice())
                .subtract(beforePoints.fullReductionPrice())
                .max(BigDecimal.ZERO);
        PointsDeduct pointsDeduct = calculatePointsDeduct(userId, pointsEligible,
                Boolean.TRUE.equals(req.getUsePoints()), isActivityType(cache.getType()));
        Amounts amounts = totalize(items, address.getCityId(), couponDiscount,
                fullReduction == null ? BigDecimal.ZERO : fullReduction.discount(),
                pointsDeduct.pointsUsedPrice());
        OrderComputedVo vo = new OrderComputedVo();
        vo.setTotalNum(amounts.totalNum());
        vo.setProTotalPrice(amounts.proTotalPrice());
        vo.setTotalPostage(amounts.totalPostage());
        vo.setPayPrice(amounts.payPrice());
        vo.setCouponId(req.getCouponId());
        vo.setCouponPrice(amounts.couponPrice());
        vo.setFullReductionPrice(amounts.fullReductionPrice());
        vo.setFullReductionName(fullReduction == null ? "" : fullReduction.name());
        vo.setDeductEnabled(pointsDeduct.enabled());
        vo.setDeductRate(pointsDeduct.rate());
        vo.setDeductMaxPercent(pointsDeduct.maxPercent());
        vo.setUserIntegral(pointsDeduct.userIntegral());
        vo.setMaxPointsUsable(pointsDeduct.maxPoints());
        vo.setMaxPointsDeductPrice(pointsDeduct.maxPrice());
        vo.setPointsDeduct(pointsDeduct.pointsUsed());
        vo.setPointsDeductPrice(amounts.pointsDeductPrice());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(Long userId, OrderCreateReq req) {
        PreOrderCache cache = requireCache(userId, req.getPreOrderNo());
        boolean seckillOrder = TYPE_SECKILL.equals(cache.getType());
        boolean bargainOrder = TYPE_BARGAIN.equals(cache.getType());
        boolean combinationOrder = TYPE_COMBINATION.equals(cache.getType());
        boolean pointsOrder = TYPE_POINTS.equals(cache.getType());
        if (isActivityType(cache.getType()) && req.getCouponId() != null) {
            throw new CheckedException("营销活动订单不能使用优惠券");
        }
        MallUserAddress address = addressService.detail(userId, req.getAddressId());
        List<OrderItemDraft> items = loadItems(userId, cache.getLines());
        Amounts base = totalize(items, address.getCityId());
        FullReductionMatch fullReduction = matchFullReduction(items, base.proTotalPrice());
        CouponUseResult coupon = null;
        BigDecimal couponDiscount = BigDecimal.ZERO;
        if (req.getCouponId() != null) {
            coupon = couponUserService.validateForOrder(userId, req.getCouponId(),
                    itemProductIds(items), itemCateIds(items), base.proTotalPrice());
            couponDiscount = coupon.getDiscount();
        }
        Amounts beforePoints = totalize(items, address.getCityId(), couponDiscount,
                fullReduction == null ? BigDecimal.ZERO : fullReduction.discount());
        BigDecimal pointsEligible = beforePoints.proTotalPrice()
                .subtract(beforePoints.couponPrice())
                .subtract(beforePoints.fullReductionPrice())
                .max(BigDecimal.ZERO);
        PointsDeduct pointsDeduct = calculatePointsDeduct(userId, pointsEligible,
                Boolean.TRUE.equals(req.getUsePoints()), isActivityType(cache.getType()));
        Amounts amounts = totalize(items, address.getCityId(), couponDiscount,
                fullReduction == null ? BigDecimal.ZERO : fullReduction.discount(),
                pointsDeduct.pointsUsedPrice());

        // 活动库存 / 限量先扣，再扣商品库存；失败由事务整体回滚
        if (seckillOrder) {
            for (OrderItemDraft item : items) {
                if (item.getSeckillId() != null && item.getSeckillSkuId() != null) {
                    seckillService.deductStock(item.getSeckillId(), item.getSeckillSkuId(),
                            item.getPayNum());
                }
            }
        } else if (bargainOrder) {
            for (OrderItemDraft item : items) {
                if (item.getBargainId() != null && item.getBargainSkuId() != null) {
                    bargainUserService.deductStock(item.getBargainId(), item.getBargainSkuId(),
                            item.getPayNum());
                }
            }
        } else if (combinationOrder) {
            for (OrderItemDraft item : items) {
                if (item.getCombinationId() != null && item.getCombinationSkuId() != null) {
                    combinationUserService.deductStock(item.getCombinationId(),
                            item.getCombinationSkuId(), item.getPayNum());
                }
            }
        }
        for (OrderItemDraft item : items) {
            deductSkuStock(item);
            deductProductStock(item);
        }

        String orderNo = generateOrderNo();
        MallOrder order = new MallOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setRealName(address.getRealName());
        order.setUserPhone(address.getPhone());
        order.setUserAddress(address.getProvince() + address.getCity()
                + address.getDistrict() + address.getDetail());
        order.setTotalNum(amounts.totalNum());
        order.setProTotalPrice(amounts.proTotalPrice());
        order.setTotalPrice(amounts.payPrice());
        order.setTotalPostage(amounts.totalPostage());
        order.setPayPostage(amounts.totalPostage());
        order.setPayPrice(amounts.payPrice());
        order.setFullReductionId(fullReduction == null ? 0L : fullReduction.id());
        order.setFullReductionName(fullReduction == null ? "" : fullReduction.name());
        order.setFullReductionPrice(amounts.fullReductionPrice());
        order.setPointsDeduct(pointsDeduct.pointsUsed());
        order.setPointsDeductPrice(amounts.pointsDeductPrice());
        if (seckillOrder) {
            for (OrderItemDraft item : items) {
                if (item.getSeckillId() != null) {
                    order.setSeckillId(item.getSeckillId());
                    order.setSeckillSkuId(item.getSeckillSkuId());
                    break;
                }
            }
            order.setCouponPrice(BigDecimal.ZERO);
        } else if (bargainOrder) {
            for (OrderItemDraft item : items) {
                if (item.getBargainId() != null) {
                    order.setBargainId(item.getBargainId());
                    order.setBargainUserId(item.getBargainUserId());
                    order.setBargainSkuId(item.getBargainSkuId());
                    break;
                }
            }
            order.setCouponPrice(BigDecimal.ZERO);
        } else if (combinationOrder) {
            for (OrderItemDraft item : items) {
                if (item.getCombinationId() != null) {
                    order.setCombinationId(item.getCombinationId());
                    order.setCombinationSkuId(item.getCombinationSkuId());
                    order.setTeamId(item.getTeamId());
                    break;
                }
            }
            order.setCouponPrice(BigDecimal.ZERO);
        } else if (pointsOrder) {
            for (OrderItemDraft item : items) {
                if (item.getPointsGoodsId() != null) {
                    order.setPointsGoodsId(item.getPointsGoodsId());
                    order.setPointsUsed(item.getPointsUsed());
                    break;
                }
            }
            order.setOrderType(1);
            order.setCouponPrice(BigDecimal.ZERO);
        } else {
            order.setOrderType(0);
            order.setCouponId(req.getCouponId());
            order.setCouponPrice(amounts.couponPrice());
        }
        boolean freePoints = pointsOrder && amounts.payPrice().signum() == 0;
        order.setPaid(freePoints);
        if (freePoints) {
            order.setPayTime(LocalDateTime.now());
            order.setPayType("points");
            order.setPayChannel("points");
        }
        order.setStatus(0);
        order.setRefundStatus(0);
        order.setIsDel(false);
        order.setIsSystemDel(false);
        order.setIsAlterPrice(false);
        order.setMark(req.getMark());
        super.save(order);
        if (pointsDeduct.pointsUsed() > 0) {
            pointsService.deductPointsForOrder(userId, pointsDeduct.pointsUsed(),
                    order.getId(), orderNo);
        }
        if (coupon != null) {
            couponUserService.markUsed(userId, req.getCouponId(), order.getId());
        }
        if (bargainOrder && order.getBargainUserId() != null) {
            bargainUserService.markOrdered(order.getBargainUserId(), order.getId());
        }
        if (pointsOrder) {
            for (OrderItemDraft item : items) {
                if (item.getPointsGoodsId() != null) {
                    PointsExchangeResult result = new PointsExchangeResult();
                    result.setGoodsId(item.getPointsGoodsId());
                    result.setProductName(item.getProductName());
                    result.setCashPrice(item.getPrice());
                    result.setNum(item.getPayNum());
                    result.setPointsUsed(item.getPointsUsed());
                    pointsService.deductForOrder(userId, result, order.getId(), orderNo);
                    break;
                }
            }
        }

        for (OrderItemDraft item : items) {
            MallOrderInfo info = new MallOrderInfo();
            info.setOrderId(order.getId());
            info.setOrderNo(orderNo);
            info.setProductId(item.getProductId());
            info.setSkuId(item.getSkuId());
            info.setProductName(item.getProductName());
            info.setImage(item.getImage());
            info.setSku(item.getSku());
            info.setPrice(item.getPrice());
            info.setPayNum(item.getPayNum());
            info.setWeight(item.getWeight());
            info.setVolume(item.getVolume());
            orderInfoMapper.insert(info);
        }
        if (TYPE_CART.equals(cache.getType()) && cache.getCartIds() != null
                && !cache.getCartIds().isEmpty()) {
            cartMapper.deletePhysically(userId, cache.getCartIds());
        }
        orderLog(order.getId(), "cache_key_create_order", "订单生成");
        redis.delete(preKey(userId, req.getPreOrderNo()));
        return orderNo;
    }

    @Override
    public IPage<OrderVo> userPage(Long userId, Page<MallOrder> page, Integer type) {
        LambdaQueryWrapper<MallOrder> lqw = Wrappers.lambdaQuery();
        lqw.eq(MallOrder::getUserId, userId);
        lqw.eq(MallOrder::getIsDel, false);
        lqw.eq(MallOrder::getIsSystemDel, false);
        applyUserStatus(lqw, type);
        lqw.orderByDesc(MallOrder::getId);
        return toVoPage(super.page(page, lqw));
    }

    @Override
    public OrderVo userDetail(Long userId, String orderNo) {
        MallOrder order = requireOwnOrder(userId, orderNo);
        return toVo(order, loadItemsByOrderIds(List.of(order.getId())), null);
    }

    @Override
    public UserOrderCountVo userStatusCount(Long userId) {
        UserOrderCountVo vo = new UserOrderCountVo();
        vo.setUnpaid(countUserOrders(userId, false, 0, null));
        vo.setNotShipped(countUserOrders(userId, true, 0, null));
        vo.setSpike(countUserOrders(userId, true, 1, null));
        vo.setBargain(countUserOrders(userId, true, 2, null));
        vo.setRefunding(countUserOrders(userId, true, null, List.of(1, 3, 4, 5)));
        vo.setRefunded(countUserOrders(userId, true, null, List.of(2)));
        return vo;
    }

    private int countUserOrders(Long userId, boolean paid, Integer status, List<Integer> refundStatuses) {
        LambdaQueryWrapper<MallOrder> lqw = Wrappers.lambdaQuery();
        lqw.eq(MallOrder::getUserId, userId);
        lqw.eq(MallOrder::getIsDel, false);
        lqw.eq(MallOrder::getIsSystemDel, false);
        lqw.eq(MallOrder::getPaid, paid);
        if (status != null) {
            lqw.eq(MallOrder::getStatus, status);
        }
        if (refundStatuses != null && !refundStatuses.isEmpty()) {
            lqw.in(MallOrder::getRefundStatus, refundStatuses);
        } else if (paid) {
            lqw.eq(MallOrder::getRefundStatus, 0);
        }
        return (int) super.count(lqw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long userId, String orderNo) {
        MallOrder order = requireOwnOrder(userId, orderNo);
        if (Boolean.TRUE.equals(order.getPaid())) {
            throw new CheckedException("已支付订单不能取消");
        }
        LambdaUpdateWrapper<MallOrder> luw = Wrappers.lambdaUpdate();
        luw.set(MallOrder::getIsDel, true);
        luw.set(MallOrder::getIsSystemDel, true);
        luw.eq(MallOrder::getId, order.getId());
        luw.eq(MallOrder::getPaid, false);
        luw.eq(MallOrder::getIsDel, false);
        if (super.update(luw)) {
            rollbackStock(order.getId());
            couponUserService.returnByOrder(order.getId());
            seckillService.returnStock(order.getSeckillId(), order.getSeckillSkuId(), order.getTotalNum());
            if (order.getBargainId() != null) {
                bargainUserService.returnStock(order.getBargainId(), order.getBargainSkuId(),
                        order.getTotalNum());
                bargainUserService.releaseOrder(order.getBargainUserId(), order.getId());
            }
            if (order.getCombinationId() != null) {
                combinationUserService.returnStock(order.getCombinationId(),
                        order.getCombinationSkuId(), order.getTotalNum());
            }
            if (Integer.valueOf(1).equals(order.getOrderType())) {
                pointsService.cancelOrder(order.getId());
            }
            pointsService.returnPointsForOrder(order.getId());
            orderLog(order.getId(), "cancel_order", "取消订单");
        } else {
            throw new CheckedException("订单状态已变化，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void take(Long userId, String orderNo) {
        MallOrder order = requireOwnOrder(userId, orderNo);
        if (!Boolean.TRUE.equals(order.getPaid()) || !Integer.valueOf(1).equals(order.getStatus())) {
            throw new CheckedException("订单状态错误");
        }
        LambdaUpdateWrapper<MallOrder> luw = Wrappers.lambdaUpdate();
        luw.set(MallOrder::getStatus, 2);
        luw.eq(MallOrder::getId, order.getId());
        luw.eq(MallOrder::getStatus, 1);
        if (super.update(luw)) {
            orderLog(order.getId(), "user_take_delivery", "用户已收货");
            pointsService.awardForOrder(order.getId(), userId, order.getPayPrice(), order.getOrderType());
            growthService.awardForOrder(order.getId(), userId, order.getPayPrice(), order.getOrderType());
            afterCommit(() -> brokerageService.freezeByNode(orderNo, "receipt"));
        } else {
            throw new CheckedException("订单状态已变化，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void userDelete(Long userId, String orderNo) {
        MallOrder order = requireOwnOrder(userId, orderNo);
        if (!Boolean.TRUE.equals(order.getPaid())) {
            throw new CheckedException("未支付订单无法删除");
        }
        boolean finished = Integer.valueOf(2).equals(order.getStatus())
                || Integer.valueOf(3).equals(order.getStatus());
        boolean refunding = Integer.valueOf(1).equals(order.getRefundStatus())
                || Integer.valueOf(3).equals(order.getRefundStatus());
        if (refunding) {
            throw new CheckedException("订单在退款流程中无法删除");
        }
        if (!finished) {
            throw new CheckedException("只能删除已收货或已完成订单");
        }
        order.setIsDel(true);
        super.updateById(order);
        orderLog(order.getId(), "remove_order", "删除订单");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundApply(Long userId, String orderNo, OrderRefundApplyReq req) {
        MallOrder order = requireOwnOrder(userId, orderNo);
        if (!Boolean.TRUE.equals(order.getPaid())) {
            throw new CheckedException("支付订单不存在");
        }
        if (Integer.valueOf(1).equals(order.getRefundStatus())) {
            throw new CheckedException("正在申请退款中");
        }
        if (Integer.valueOf(2).equals(order.getRefundStatus())) {
            throw new CheckedException("订单已退款");
        }
        if (Integer.valueOf(3).equals(order.getRefundStatus())) {
            throw new CheckedException("订单退款中");
        }
        if (Integer.valueOf(4).equals(order.getRefundStatus())
                || Integer.valueOf(5).equals(order.getRefundStatus())) {
            throw new CheckedException("订单正在退货处理中");
        }
        int refundType = req.getRefundType() == null ? 1 : req.getRefundType();
        if (refundType != 1 && refundType != 2) {
            throw new CheckedException("退款类型不正确");
        }
        BigDecimal payPrice = order.getPayPrice() == null ? BigDecimal.ZERO : order.getPayPrice();
        BigDecimal applyAmount;
        String refundItemsJson = "";
        boolean hasSelectedItems = req.getItems() != null && !req.getItems().isEmpty();
        if (hasSelectedItems) {
            List<MallOrderInfo> infos = orderInfoMapper.selectList(
                    Wrappers.<MallOrderInfo>lambdaQuery()
                            .eq(MallOrderInfo::getOrderId, order.getId()));
            Map<Long, MallOrderInfo> infoMap = new LinkedHashMap<>();
            for (MallOrderInfo info : infos) {
                infoMap.put(info.getId(), info);
            }
            Map<Long, Integer> numMap = new LinkedHashMap<>();
            for (OrderRefundItem reqItem : req.getItems()) {
                Long infoId = reqItem.getOrderInfoId();
                if (infoId == null) {
                    throw new CheckedException("退款商品明细不存在");
                }
                MallOrderInfo info = infoMap.get(infoId);
                if (info == null) {
                    throw new CheckedException("退款商品不属于该订单");
                }
                int num = reqItem.getNum() == null ? 0 : reqItem.getNum();
                if (num <= 0) {
                    throw new CheckedException("退款数量必须大于0");
                }
                if (info.getPayNum() == null || num > info.getPayNum()) {
                    throw new CheckedException("退款数量不能大于购买数量");
                }
                if (numMap.containsKey(infoId)) {
                    throw new CheckedException("退款商品重复");
                }
                numMap.put(infoId, num);
            }
            BigDecimal selectedGoods = BigDecimal.ZERO;
            boolean allSelected = numMap.size() == infos.size() && !infos.isEmpty();
            for (MallOrderInfo info : infos) {
                Integer num = numMap.get(info.getId());
                if (num == null || info.getPayNum() == null || num < info.getPayNum()) {
                    allSelected = false;
                }
                if (num != null) {
                    BigDecimal price = info.getPrice() == null ? BigDecimal.ZERO : info.getPrice();
                    selectedGoods = selectedGoods.add(price.multiply(BigDecimal.valueOf(num)));
                }
            }
            BigDecimal payPostage = order.getPayPostage() == null
                    ? BigDecimal.ZERO : order.getPayPostage();
            BigDecimal proTotal = order.getProTotalPrice() == null
                    ? BigDecimal.ZERO : order.getProTotalPrice();
            BigDecimal payGoods = payPrice.subtract(payPostage).max(BigDecimal.ZERO);
            BigDecimal ratio = proTotal.signum() > 0 && payGoods.signum() > 0
                    ? payGoods.divide(proTotal, 6, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            if (allSelected) {
                applyAmount = payPrice;
            } else {
                applyAmount = selectedGoods.multiply(ratio).setScale(2, RoundingMode.HALF_UP)
                        .min(payPrice);
            }
            if (applyAmount.signum() <= 0) {
                throw new CheckedException("退款金额必须大于0");
            }
            List<OrderRefundItem> refundItems = new ArrayList<>();
            for (MallOrderInfo info : infos) {
                Integer num = numMap.get(info.getId());
                if (num == null) {
                    continue;
                }
                BigDecimal price = info.getPrice() == null ? BigDecimal.ZERO : info.getPrice();
                BigDecimal itemAmount = allSelected
                        ? (info.getPayNum() != null && info.getPayNum().equals(num)
                                ? price.multiply(BigDecimal.valueOf(num)) : BigDecimal.ZERO)
                        : price.multiply(BigDecimal.valueOf(num)).multiply(ratio)
                                .setScale(2, RoundingMode.HALF_UP);
                OrderRefundItem item = new OrderRefundItem();
                item.setOrderInfoId(info.getId());
                item.setProductId(info.getProductId());
                item.setSkuId(info.getSkuId());
                item.setProductName(info.getProductName());
                item.setImage(info.getImage());
                item.setSku(info.getSku());
                item.setPrice(price);
                item.setNum(num);
                item.setAmount(itemAmount);
                refundItems.add(item);
            }
            refundItemsJson = JSONUtil.toJsonStr(refundItems);
        } else {
            applyAmount = req.getRefundAmount() == null ? payPrice : req.getRefundAmount();
        }
        if (applyAmount == null || applyAmount.signum() <= 0) {
            throw new CheckedException("退款金额必须大于0");
        }
        if (applyAmount.compareTo(payPrice) > 0) {
            throw new CheckedException("退款金额不能大于实付金额");
        }
        LambdaUpdateWrapper<MallOrder> luw = Wrappers.lambdaUpdate();
        luw.set(MallOrder::getRefundStatus, 1);
        luw.set(MallOrder::getRefundType, refundType);
        luw.set(MallOrder::getRefundApplyAmount, applyAmount);
        luw.set(MallOrder::getRefundItemsJson, refundItemsJson);
        luw.set(MallOrder::getRefundReasonTime, LocalDateTime.now());
        luw.set(MallOrder::getRefundReasonWap, req.getRefundReasonWap());
        luw.set(MallOrder::getRefundReasonWapExplain, req.getRefundReasonWapExplain());
        luw.set(MallOrder::getRefundReasonWapImg, req.getRefundReasonWapImg());
        luw.set(MallOrder::getRefundReturnDeliveryName, "");
        luw.set(MallOrder::getRefundReturnDeliveryId, "");
        luw.set(MallOrder::getRefundReturnTime, null);
        luw.set(MallOrder::getRefundPrice, BigDecimal.ZERO);
        luw.eq(MallOrder::getId, order.getId());
        luw.eq(MallOrder::getPaid, true);
        luw.eq(MallOrder::getRefundStatus, 0);
        if (super.update(luw)) {
            String itemNote = hasSelectedItems
                    ? "（按商品项部分退款：" + req.getItems().size() + "项）" : "";
            orderLog(order.getId(), "apply_refund",
                    "用户申请" + (refundType == 2 ? "退货退款" : "仅退款") + "，金额"
                            + applyAmount.toPlainString() + "元" + itemNote
                            + "，原因：" + req.getRefundReasonWap());
        } else {
            throw new CheckedException("订单状态已变化，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitReturnDelivery(Long userId, String orderNo, String deliveryName, String deliveryId) {
        MallOrder order = requireOwnOrder(userId, orderNo);
        if (!Boolean.TRUE.equals(order.getPaid())
                || !Integer.valueOf(4).equals(order.getRefundStatus())
                || !Integer.valueOf(2).equals(order.getRefundType())) {
            throw new CheckedException("当前订单无需填写退货物流");
        }
        if (!StringUtils.hasText(deliveryName) || !StringUtils.hasText(deliveryId)) {
            throw new CheckedException("请填写退货物流信息");
        }
        LambdaUpdateWrapper<MallOrder> luw = Wrappers.lambdaUpdate();
        luw.set(MallOrder::getRefundStatus, 5);
        luw.set(MallOrder::getRefundReturnDeliveryName, deliveryName.trim());
        luw.set(MallOrder::getRefundReturnDeliveryId, deliveryId.trim());
        luw.set(MallOrder::getRefundReturnTime, LocalDateTime.now());
        luw.eq(MallOrder::getId, order.getId());
        luw.eq(MallOrder::getRefundStatus, 4);
        if (!super.update(luw)) {
            throw new CheckedException("订单状态已变化，请刷新后重试");
        }
        orderLog(order.getId(), "refund_return_delivery",
                "买家已退货：" + deliveryName.trim() + " " + deliveryId.trim());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void agreeReturn(String orderNo) {
        MallOrder order = requireAdminOrder(orderNo);
        if (!Boolean.TRUE.equals(order.getPaid())
                || !Integer.valueOf(1).equals(order.getRefundStatus())
                || !Integer.valueOf(2).equals(order.getRefundType())) {
            throw new CheckedException("当前订单不是待处理的退货退款申请");
        }
        LambdaUpdateWrapper<MallOrder> luw = Wrappers.lambdaUpdate();
        luw.set(MallOrder::getRefundStatus, 4);
        luw.eq(MallOrder::getId, order.getId());
        luw.eq(MallOrder::getRefundStatus, 1);
        if (!super.update(luw)) {
            throw new CheckedException("订单状态已变化，请刷新后重试");
        }
        orderLog(order.getId(), "refund_agree_return", "商家同意退货，等待买家填写退货物流");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderPayVo pay(Long userId, String orderNo, String payType) {
        if (PAY_TYPE_WEIXIN.equals(payType)) {
            MallOrder order = requireOwnOrder(userId, orderNo);
            if (Boolean.TRUE.equals(order.getPaid())) {
                throw new CheckedException("订单已支付");
            }
            MallUser user = userMapper.selectById(userId);
            if (user == null) {
                throw new CheckedException("用户不存在");
            }
            String openid = user.getOpenid() == null ? "" : user.getOpenid();
            Map<String, String> payParams = wechatPayService.createJsapiParams(order, openid);
            OrderPayVo vo = new OrderPayVo();
            vo.setOrderNo(orderNo);
            vo.setPayType(PAY_TYPE_WEIXIN);
            vo.setPayPrice(order.getPayPrice() == null ? BigDecimal.ZERO : order.getPayPrice());
            vo.setPaid(false);
            vo.setPayParams(payParams);
            return vo;
        }
        if (!PAY_TYPE_YUE.equals(payType)) {
            throw new CheckedException("暂不支持该支付方式");
        }
        MallOrder order = requireOwnOrder(userId, orderNo);
        if (Boolean.TRUE.equals(order.getPaid())) {
            throw new CheckedException("订单已支付");
        }
        BigDecimal payPrice = order.getPayPrice() == null ? BigDecimal.ZERO : order.getPayPrice();

        LambdaUpdateWrapper<MallUser> userUpdate = Wrappers.lambdaUpdate();
        userUpdate.setSql("now_money = now_money - " + payPrice.toPlainString());
        userUpdate.setSql("pay_count = IFNULL(pay_count, 0) + 1");
        userUpdate.eq(MallUser::getId, userId);
        userUpdate.ge(MallUser::getNowMoney, payPrice);
        if (userMapper.update(null, userUpdate) == 0) {
            throw new CheckedException("用户余额不足");
        }

        LambdaUpdateWrapper<MallOrder> orderUpdate = Wrappers.lambdaUpdate();
        orderUpdate.set(MallOrder::getPaid, true);
        orderUpdate.set(MallOrder::getPayTime, LocalDateTime.now());
        orderUpdate.set(MallOrder::getPayType, PAY_TYPE_YUE);
        orderUpdate.set(MallOrder::getPayChannel, PAY_TYPE_YUE);
        orderUpdate.eq(MallOrder::getId, order.getId());
        orderUpdate.eq(MallOrder::getPaid, false);
        orderUpdate.eq(MallOrder::getIsDel, false);
        if (!super.update(orderUpdate)) {
            throw new CheckedException("订单已支付");
        }
        if (order.getCombinationId() != null) {
            combinationUserService.onOrderPaid(order.getId(), userId,
                    order.getCombinationId(), order.getTeamId());
        }

        MallUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new CheckedException("用户不存在");
        }
        MallUserBill bill = new MallUserBill();
        bill.setUserId(userId);
        bill.setCategory("money");
        bill.setType(BILL_TYPE_ORDER);
        bill.setTitle("购买商品");
        bill.setPrice(payPrice);
        bill.setBalance(user.getNowMoney());
        bill.setMark("支付" + payPrice + "元购买商品");
        billMapper.insert(bill);
        orderLog(order.getId(), "pay_success", "用户付款成功");
        afterCommit(() -> {
            brokerageService.generateOnPay(order.getId());
            subscribeService.sendOrderPaid(order);
        });

        OrderPayVo vo = new OrderPayVo();
        vo.setOrderNo(orderNo);
        vo.setPayType(PAY_TYPE_YUE);
        vo.setPayPrice(payPrice);
        vo.setPaid(true);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markWechatPaid(String orderNo, Long tenantId, String transactionId) {
        if (tenantId == null) {
            doMarkWechatPaid(orderNo, transactionId);
            return;
        }
        TenantBroker.runAs(tenantId, id -> doMarkWechatPaid(orderNo, transactionId));
    }

    private void doMarkWechatPaid(String orderNo, String transactionId) {
        MallOrder order = super.getOne(Wrappers.<MallOrder>lambdaQuery()
                .eq(MallOrder::getOrderNo, orderNo)
                .last("limit 1"), false);
        if (order == null) {
            throw new CheckedException("订单不存在");
        }
        markWechatPaidInternal(order, transactionId);
    }

    private void markWechatPaidInternal(MallOrder order, String transactionId) {
        if (Boolean.TRUE.equals(order.getPaid())) {
            return;
        }
        LambdaUpdateWrapper<MallOrder> orderUpdate = Wrappers.lambdaUpdate();
        orderUpdate.set(MallOrder::getPaid, true);
        orderUpdate.set(MallOrder::getPayTime, LocalDateTime.now());
        orderUpdate.set(MallOrder::getPayType, PAY_TYPE_WEIXIN);
        orderUpdate.set(MallOrder::getPayChannel, PAY_TYPE_WEIXIN);
        orderUpdate.eq(MallOrder::getId, order.getId());
        orderUpdate.eq(MallOrder::getPaid, false);
        orderUpdate.eq(MallOrder::getIsDel, false);
        if (!super.update(orderUpdate)) {
            MallOrder latest = super.getById(order.getId());
            if (latest != null && Boolean.TRUE.equals(latest.getPaid())) {
                return;
            }
            throw new CheckedException("订单状态已变化，请刷新后重试");
        }
        LambdaUpdateWrapper<MallUser> userUpdate = Wrappers.lambdaUpdate();
        userUpdate.setSql("pay_count = IFNULL(pay_count, 0) + 1");
        userUpdate.eq(MallUser::getId, order.getUserId());
        userMapper.update(null, userUpdate);
        if (order.getCombinationId() != null) {
            combinationUserService.onOrderPaid(order.getId(), order.getUserId(),
                    order.getCombinationId(), order.getTeamId());
        }
        orderLog(order.getId(), "pay_success", StringUtils.hasText(transactionId)
                ? "用户微信支付成功（" + transactionId + "）" : "用户微信支付成功");
        afterCommit(() -> {
            brokerageService.generateOnPay(order.getId());
            subscribeService.sendOrderPaid(order);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markWechatRefundResult(String orderNo, String outRefundNo,
                                       String refundStatus, Long tenantId) {
        Long effectiveTenant = tenantId;
        if (effectiveTenant == null) {
            MallOrder found = super.getOne(Wrappers.<MallOrder>lambdaQuery()
                    .eq(MallOrder::getOrderNo, orderNo)
                    .last("limit 1"), false);
            if (found == null) {
                throw new CheckedException("订单不存在");
            }
            effectiveTenant = found.getTenantId();
        }
        if (effectiveTenant == null) {
            doMarkWechatRefundResult(orderNo, outRefundNo, refundStatus);
            return;
        }
        TenantBroker.runAs(effectiveTenant,
                id -> doMarkWechatRefundResult(orderNo, outRefundNo, refundStatus));
    }

    private void doMarkWechatRefundResult(String orderNo, String outRefundNo, String refundStatus) {
        MallOrder order = super.getOne(Wrappers.<MallOrder>lambdaQuery()
                .eq(MallOrder::getOrderNo, orderNo)
                .last("limit 1"), false);
        if (order == null) {
            throw new CheckedException("订单不存在");
        }
        String status = refundStatus == null ? "" : refundStatus.toUpperCase();
        if ("SUCCESS".equals(status)) {
            if (Integer.valueOf(2).equals(order.getRefundStatus())) {
                return;
            }
            LambdaUpdateWrapper<MallOrder> luw = Wrappers.lambdaUpdate();
            luw.set(MallOrder::getRefundStatus, 2);
            luw.eq(MallOrder::getId, order.getId());
            luw.eq(MallOrder::getRefundStatus, 3);
            if (super.update(luw)) {
                orderLog(order.getId(), "refund_price",
                        "微信退款回调成功" + (StringUtils.hasText(outRefundNo)
                                ? "（" + outRefundNo + "）" : ""));
            } else {
                MallOrder latest = super.getById(order.getId());
                if (latest == null || !Integer.valueOf(2).equals(latest.getRefundStatus())) {
                    log.warn("微信退款回调状态未更新：orderNo={}, outRefundNo={}, currentRefundStatus={}",
                            orderNo, outRefundNo, order.getRefundStatus());
                }
            }
            return;
        }
        if (StringUtils.hasText(status)) {
            orderLog(order.getId(), "refund_notify",
                    "微信退款回调状态：" + status
                            + (StringUtils.hasText(outRefundNo) ? "（" + outRefundNo + "）" : ""));
        }
    }

    // ==================== 管理端 ====================

    @Override
    public IPage<OrderVo> adminPage(Page<MallOrder> page, AdminOrderPageQuery query) {
        List<Long> userIds = resolveUserIds(query);
        if (userIds != null && userIds.isEmpty()) {
            Page<OrderVo> empty = new Page<>(page.getCurrent(), page.getSize(), 0);
            empty.setRecords(new ArrayList<>());
            return empty;
        }
        LambdaQueryWrapper<MallOrder> lqw = Wrappers.lambdaQuery();
        baseFilters(lqw, query, userIds);
        applyAdminStatus(lqw, query.getStatus());
        lqw.orderByDesc(MallOrder::getId);
        return toVoPage(super.page(page, lqw));
    }

    @Override
    public OrderCountVo statusCount(AdminOrderPageQuery query) {
        OrderCountVo vo = new OrderCountVo();
        List<Long> userIds = resolveUserIds(query);
        if (userIds != null && userIds.isEmpty()) {
            vo.setAll(0);
            vo.setUnPaid(0);
            vo.setNotShipped(0);
            vo.setSpike(0);
            vo.setBargain(0);
            vo.setComplete(0);
            vo.setRefunding(0);
            vo.setRefunded(0);
            vo.setDeleted(0);
            return vo;
        }
        vo.setAll(countByStatus(query, userIds, null));
        vo.setUnPaid(countByStatus(query, userIds, "unPaid"));
        vo.setNotShipped(countByStatus(query, userIds, "notShipped"));
        vo.setSpike(countByStatus(query, userIds, "spike"));
        vo.setBargain(countByStatus(query, userIds, "bargain"));
        vo.setComplete(countByStatus(query, userIds, "complete"));
        vo.setRefunding(countByStatus(query, userIds, "refunding"));
        vo.setRefunded(countByStatus(query, userIds, "refunded"));
        vo.setDeleted(countByStatus(query, userIds, "deleted"));
        return vo;
    }

    @Override
    public OrderVo adminDetail(String orderNo) {
        MallOrder order = requireAdminOrder(orderNo);
        OrderVo vo = toVo(order, loadItemsByOrderIds(List.of(order.getId())), null);
        List<MallProductReply> replies = productReplyMapper.selectList(
                Wrappers.<MallProductReply>lambdaQuery()
                        .eq(MallProductReply::getOrderId, order.getId())
                        .orderByAsc(MallProductReply::getId));
        vo.setReplies(replies);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void send(String orderNo, OrderSendReq req) {
        MallOrder order = requireAdminOrder(orderNo);
        if (Boolean.TRUE.equals(order.getIsDel())) {
            throw new CheckedException("订单已删除,不能发货!");
        }
        if (!Boolean.TRUE.equals(order.getPaid())) {
            throw new CheckedException("订单未支付,不能发货!");
        }
        if (order.getStatus() != null && order.getStatus() > 0) {
            throw new CheckedException("订单已发货请勿重复操作!");
        }
        String deliveryType = req.getDeliveryType();
        switch (deliveryType) {
            case "express" -> {
                if (!StringUtils.hasText(req.getDeliveryName())) {
                    throw new CheckedException("请输入快递公司");
                }
                if (!StringUtils.hasText(req.getDeliveryId())) {
                    throw new CheckedException("请输入快递单号");
                }
                order.setDeliveryName(req.getDeliveryName().trim());
                order.setDeliveryId(req.getDeliveryId().trim());
                order.setDeliveryCode(StringUtils.hasText(req.getDeliveryCode())
                        ? req.getDeliveryCode().trim() : null);
                orderLog(order.getId(), "express", "已发货 快递公司：" + order.getDeliveryName()
                        + ", 快递单号：" + order.getDeliveryId());
            }
            case "send" -> {
                if (!StringUtils.hasText(req.getDeliveryName())) {
                    throw new CheckedException("请输入送货人姓名");
                }
                if (!StringUtils.hasText(req.getDeliveryId())) {
                    throw new CheckedException("请输入送货人电话");
                }
                if (!PHONE_PATTERN.matcher(req.getDeliveryId().trim()).matches()) {
                    throw new CheckedException("送货人联系方式格式有误");
                }
                order.setDeliveryName(req.getDeliveryName().trim());
                order.setDeliveryId(req.getDeliveryId().trim());
                order.setDeliveryCode(null);
                orderLog(order.getId(), "delivery", "已配送 发货人：" + order.getDeliveryName()
                        + ", 发货人电话：" + order.getDeliveryId());
            }
            case "fictitious" -> {
                order.setDeliveryName(null);
                order.setDeliveryId(null);
                order.setDeliveryCode(null);
                orderLog(order.getId(), "delivery_fictitious", "已虚拟发货");
            }
            default -> throw new CheckedException("类型错误");
        }
        order.setDeliveryType(deliveryType);
        order.setStatus(1);
        super.updateById(order);
        afterCommit(() -> subscribeService.sendOrderShipped(order));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void tracking(String orderNo, OrderTrackingReq req) {
        MallOrder order = requireAdminOrder(orderNo);
        if (Boolean.TRUE.equals(order.getIsDel())) {
            throw new CheckedException("订单已删除,不能修改运单号!");
        }
        if (!Integer.valueOf(1).equals(order.getStatus())) {
            throw new CheckedException("待收货订单才能修改运单号");
        }
        switch (order.getDeliveryType() == null ? "" : order.getDeliveryType()) {
            case "express" -> {
                if (!StringUtils.hasText(req.getDeliveryName())) {
                    throw new CheckedException("请输入快递公司");
                }
                if (!StringUtils.hasText(req.getDeliveryId())) {
                    throw new CheckedException("请输入快递单号");
                }
                order.setDeliveryName(req.getDeliveryName().trim());
                order.setDeliveryId(req.getDeliveryId().trim());
                if (StringUtils.hasText(req.getDeliveryCode())) {
                    order.setDeliveryCode(req.getDeliveryCode().trim());
                }
            }
            case "send" -> {
                if (!StringUtils.hasText(req.getDeliveryName())) {
                    throw new CheckedException("请输入送货人姓名");
                }
                if (!StringUtils.hasText(req.getDeliveryId())) {
                    throw new CheckedException("请输入送货人电话");
                }
                if (!PHONE_PATTERN.matcher(req.getDeliveryId().trim()).matches()) {
                    throw new CheckedException("送货人联系方式格式有误");
                }
                order.setDeliveryName(req.getDeliveryName().trim());
                order.setDeliveryId(req.getDeliveryId().trim());
            }
            default -> throw new CheckedException("当前发货类型不支持修改运单号");
        }
        super.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void mark(String orderNo, String remark) {
        MallOrder order = requireAdminOrder(orderNo);
        order.setRemark(remark);
        super.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void price(String orderNo, OrderPriceReq req) {
        MallOrder order = requireAdminOrder(orderNo);
        if (Boolean.TRUE.equals(order.getPaid())) {
            throw new CheckedException("订单号为 " + orderNo + " 的订单已支付");
        }
        if (Boolean.TRUE.equals(order.getIsAlterPrice())) {
            throw new CheckedException("系统只支持一次改价");
        }
        if (order.getPayPrice() != null && order.getPayPrice().compareTo(req.getPayPrice()) == 0) {
            throw new CheckedException("修改价格不能和原支付价格相同 原价 "
                    + order.getPayPrice() + " 修改价 " + req.getPayPrice());
        }
        BigDecimal oldPrice = order.getPayPrice();
        LambdaUpdateWrapper<MallOrder> luw = Wrappers.lambdaUpdate();
        luw.set(MallOrder::getPayPrice, req.getPayPrice());
        luw.set(MallOrder::getBeforePayPrice, oldPrice);
        luw.set(MallOrder::getIsAlterPrice, true);
        luw.eq(MallOrder::getId, order.getId());
        luw.eq(MallOrder::getPaid, false);
        luw.eq(MallOrder::getIsAlterPrice, false);
        if (!super.update(luw)) {
            throw new CheckedException("订单已支付或已改价，请刷新后重试");
        }
        orderLog(order.getId(), "order_edit", "订单价格 " + oldPrice
                + " 修改实际支付金额为 " + req.getPayPrice() + " 元");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refund(String orderNo, OrderRefundReq req) {
        MallOrder order = requireAdminOrder(orderNo);
        if (!Boolean.TRUE.equals(order.getPaid())) {
            throw new CheckedException("未支付无法退款");
        }
        if (Integer.valueOf(2).equals(order.getRefundStatus())) {
            throw new CheckedException("订单已退款，请勿重复操作");
        }
        if (Integer.valueOf(3).equals(order.getRefundStatus())) {
            throw new CheckedException("订单退款处理中，请勿重复操作");
        }
        boolean wechatRefund = PAY_TYPE_WEIXIN.equals(order.getPayType());
        if (!PAY_TYPE_YUE.equals(order.getPayType()) && !wechatRefund) {
            throw new CheckedException("暂不支持该支付方式退款");
        }
        int refundType = order.getRefundType() == null ? 1 : order.getRefundType();
        if (refundType == 2
                && !Integer.valueOf(4).equals(order.getRefundStatus())
                && !Integer.valueOf(5).equals(order.getRefundStatus())) {
            throw new CheckedException("退货退款需先同意退货并由买家填写退货物流");
        }
        BigDecimal refunded = order.getRefundPrice() == null
                ? BigDecimal.ZERO : order.getRefundPrice();
        BigDecimal amount = req.getAmount();
        if (refunded.add(amount).compareTo(order.getPayPrice()) > 0) {
            throw new CheckedException("退款金额大于支付金额，请修改退款金额");
        }
        int targetRefundStatus = 2;
        if (wechatRefund) {
            String refundStatus = wechatPayService.refund(order, amount, "R" + orderNo, "订单退款");
            if ("ABNORMAL".equals(refundStatus) || "CLOSED".equals(refundStatus)) {
                throw new CheckedException("微信退款失败：" + refundStatus);
            }
            if (!"SUCCESS".equals(refundStatus)) {
                targetRefundStatus = 3;
            }
        }

        LambdaUpdateWrapper<MallOrder> luw = Wrappers.lambdaUpdate();
        luw.set(MallOrder::getRefundStatus, targetRefundStatus);
        luw.set(MallOrder::getRefundPrice, amount);
        luw.eq(MallOrder::getId, order.getId());
        luw.eq(MallOrder::getPaid, true);
        luw.in(MallOrder::getRefundStatus, 0, 1, 4, 5);
        if (!super.update(luw)) {
            throw new CheckedException("订单状态已变化，请刷新后重试");
        }
        boolean hasRefundItems = StringUtils.hasText(order.getRefundItemsJson());
        boolean fullRefund = !hasRefundItems
                || amount.compareTo(order.getPayPrice() == null ? BigDecimal.ZERO : order.getPayPrice()) >= 0;
        if (fullRefund) {
            couponUserService.returnByOrder(order.getId());
            seckillService.returnStock(order.getSeckillId(), order.getSeckillSkuId(), order.getTotalNum());
            if (order.getBargainId() != null) {
                bargainUserService.returnStock(order.getBargainId(), order.getBargainSkuId(),
                        order.getTotalNum());
                bargainUserService.releaseOrder(order.getBargainUserId(), order.getId());
            }
            if (order.getCombinationId() != null) {
                combinationUserService.returnStock(order.getCombinationId(),
                        order.getCombinationSkuId(), order.getTotalNum());
                combinationUserService.onOrderRefund(order.getId());
            }
            if (Integer.valueOf(1).equals(order.getOrderType())) {
                pointsService.refundOrder(order.getId());
            }
            pointsService.returnPointsForOrder(order.getId());
            growthService.deductForRefund(order.getId());
        }

        if (!wechatRefund) {
            LambdaUpdateWrapper<MallUser> userUpdate = Wrappers.lambdaUpdate();
            userUpdate.setSql("now_money = now_money + " + amount.toPlainString());
            userUpdate.eq(MallUser::getId, order.getUserId());
            if (userMapper.update(null, userUpdate) == 0) {
                throw new CheckedException("余额退款失败，请稍后重试");
            }
            MallUser user = userMapper.selectById(order.getUserId());
            if (user == null) {
                throw new CheckedException("用户不存在");
            }
            MallUserBill bill = new MallUserBill();
            bill.setUserId(order.getUserId());
            bill.setCategory("money");
            bill.setType(BILL_TYPE_REFUND);
            bill.setTitle("商品退款");
            bill.setPrice(amount);
            bill.setBalance(user.getNowMoney());
            bill.setMark("订单退款到余额" + amount + "元");
            billMapper.insert(bill);
        }

        if (hasRefundItems) {
            rollbackStockByItems(order.getRefundItemsJson());
        } else {
            rollbackStock(order.getId());
        }
        brokerageService.invalidateByOrder(orderNo);
        orderLog(order.getId(), "refund_price", wechatRefund
                ? "微信原路退款" + amount.toPlainString() + "元，状态：" + targetRefundStatus
                : "退款给用户" + amount + "元");
        final BigDecimal notifyAmount = amount;
        final boolean notifyWechat = wechatRefund;
        final int notifyStatus = targetRefundStatus;
        afterCommit(() -> subscribeService.sendOrderRefund(order, notifyAmount,
                notifyWechat && notifyStatus == 3 ? "退款处理中" : "已退款"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundRefuse(String orderNo, OrderRefuseReq req) {
        MallOrder order = requireAdminOrder(orderNo);
        if (!Integer.valueOf(1).equals(order.getRefundStatus())
                && !Integer.valueOf(4).equals(order.getRefundStatus())
                && !Integer.valueOf(5).equals(order.getRefundStatus())) {
            throw new CheckedException("订单未申请退款");
        }
        LambdaUpdateWrapper<MallOrder> luw = Wrappers.lambdaUpdate();
        luw.set(MallOrder::getRefundStatus, 0);
        luw.set(MallOrder::getRefundReason, req.getReason());
        luw.set(MallOrder::getRefundItemsJson, "");
        luw.eq(MallOrder::getId, order.getId());
        luw.in(MallOrder::getRefundStatus, 1, 4, 5);
        if (!super.update(luw)) {
            throw new CheckedException("订单状态已变化，请刷新后重试");
        }
        orderLog(order.getId(), "refund_refuse", "不退款原因：" + req.getReason());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminDelete(String orderNo) {
        MallOrder order = requireAdminOrder(orderNo);
        if (Boolean.TRUE.equals(order.getIsSystemDel())) {
            throw new CheckedException("此订单已经被删除了!");
        }
        if (!Boolean.TRUE.equals(order.getIsDel())) {
            throw new CheckedException("您选择的的订单存在用户未删除的订单，无法删除用户未删除的订单！");
        }
        order.setIsSystemDel(true);
        super.updateById(order);
    }

    @Override
    public IPage<OrderLogVo> logs(Page<MallOrderStatus> page, String orderNo) {
        MallOrder order = requireAdminOrder(orderNo);
        LambdaQueryWrapper<MallOrderStatus> lqw = Wrappers.lambdaQuery();
        lqw.eq(MallOrderStatus::getOrderId, order.getId());
        lqw.orderByDesc(MallOrderStatus::getId);
        IPage<MallOrderStatus> result = orderStatusMapper.selectPage(page, lqw);
        Page<OrderLogVo> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(status -> {
            OrderLogVo vo = new OrderLogVo();
            BeanUtils.copyProperties(status, vo);
            return vo;
        }).collect(Collectors.toList()));
        return voPage;
    }

    // ==================== 预下单与金额 ====================

    private boolean isActivityType(String type) {
        return TYPE_SECKILL.equals(type) || TYPE_BARGAIN.equals(type)
                || TYPE_COMBINATION.equals(type) || TYPE_POINTS.equals(type);
    }

    private List<PreOrderLine> preLines(Long userId, OrderPreReq req) {
        if (TYPE_CART.equals(req.getType())) {
            if (req.getCartIds() == null || req.getCartIds().isEmpty()) {
                throw new CheckedException("请选择要购买的商品");
            }
            List<MallCart> carts = cartService.listOwned(userId, req.getCartIds());
            return carts.stream().map(cart -> {
                PreOrderLine line = new PreOrderLine();
                line.setProductId(cart.getProductId());
                line.setSkuId(cart.getSkuId());
                line.setPayNum(cart.getCartNum());
                return line;
            }).collect(Collectors.toList());
        }
        if (TYPE_BUY_NOW.equals(req.getType())) {
            if (req.getProductId() == null || req.getSkuId() == null) {
                throw new CheckedException("请选择商品规格");
            }
            int num = req.getNum() == null ? 1 : req.getNum();
            if (num < 1 || num > 99) {
                throw new CheckedException("购买数量须在 1-99 之间");
            }
            PreOrderLine line = new PreOrderLine();
            line.setProductId(req.getProductId());
            line.setSkuId(req.getSkuId());
            line.setPayNum(num);
            return List.of(line);
        }
        if (TYPE_SECKILL.equals(req.getType())) {
            if (req.getSeckillId() == null || req.getSeckillSkuId() == null) {
                throw new CheckedException("请选择秒杀商品规格");
            }
            int num = req.getNum() == null ? 1 : req.getNum();
            if (num < 1 || num > 99) {
                throw new CheckedException("购买数量须在 1-99 之间");
            }
            PreOrderLine line = new PreOrderLine();
            line.setSeckillId(req.getSeckillId());
            line.setSeckillSkuId(req.getSeckillSkuId());
            line.setPayNum(num);
            return List.of(line);
        }
        if (TYPE_BARGAIN.equals(req.getType())) {
            if (req.getBargainId() == null || req.getBargainUserId() == null) {
                throw new CheckedException("请选择砍价记录");
            }
            int num = req.getNum() == null ? 1 : req.getNum();
            if (num != 1) {
                throw new CheckedException("砍价商品限购 1 件");
            }
            PreOrderLine line = new PreOrderLine();
            line.setBargainId(req.getBargainId());
            line.setBargainUserId(req.getBargainUserId());
            line.setPayNum(1);
            return List.of(line);
        }
        if (TYPE_COMBINATION.equals(req.getType())) {
            if (req.getCombinationId() == null || req.getCombinationSkuId() == null
                    || req.getTeamId() == null) {
                throw new CheckedException("请选择拼团商品和团");
            }
            int num = req.getNum() == null ? 1 : req.getNum();
            if (num < 1 || num > 99) {
                throw new CheckedException("购买数量须在 1-99 之间");
            }
            PreOrderLine line = new PreOrderLine();
            line.setCombinationId(req.getCombinationId());
            line.setCombinationSkuId(req.getCombinationSkuId());
            line.setTeamId(req.getTeamId());
            line.setPayNum(num);
            return List.of(line);
        }
        if (TYPE_POINTS.equals(req.getType())) {
            if (req.getPointsGoodsId() == null) {
                throw new CheckedException("请选择积分兑换商品");
            }
            int num = req.getNum() == null ? 1 : req.getNum();
            if (num < 1 || num > 99) {
                throw new CheckedException("兑换数量须在 1-99 之间");
            }
            PreOrderLine line = new PreOrderLine();
            line.setPointsGoodsId(req.getPointsGoodsId());
            line.setPayNum(num);
            return List.of(line);
        }
        throw new CheckedException("下单来源有误");
    }

    /**
     * 按商品行实时读取商品与 SKU，校验上架与库存，生成快照
     */
    private List<OrderItemDraft> loadItems(Long userId, List<PreOrderLine> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new CheckedException("请选择要购买的商品");
        }
        boolean hasSeckill = lines.stream().anyMatch(line -> line.getSeckillId() != null);
        boolean hasBargain = lines.stream().anyMatch(line -> line.getBargainId() != null);
        boolean hasCombination = lines.stream().anyMatch(line -> line.getCombinationId() != null);
        boolean hasPoints = lines.stream().anyMatch(line -> line.getPointsGoodsId() != null);
        if (hasSeckill || hasBargain || hasCombination || hasPoints) {
            if (lines.size() != 1
                    || (hasSeckill && (hasBargain || hasCombination || hasPoints))
                    || (hasBargain && (hasCombination || hasPoints))
                    || (hasCombination && hasPoints)) {
                throw new CheckedException("营销活动商品不能与普通商品一起结算");
            }
            if (hasSeckill) {
                return loadSeckillItems(userId, lines);
            }
            if (hasBargain) {
                return loadBargainItems(userId, lines);
            }
            if (hasCombination) {
                return loadCombinationItems(userId, lines);
            }
            return loadPointsItems(userId, lines);
        }
        List<Long> productIds = lines.stream().map(PreOrderLine::getProductId)
                .filter(java.util.Objects::nonNull).distinct().toList();
        List<Long> skuIds = lines.stream().map(PreOrderLine::getSkuId)
                .filter(java.util.Objects::nonNull).distinct().toList();
        if (productIds.isEmpty() || skuIds.isEmpty()) {
            throw new CheckedException("商品数据有误，请重新选择");
        }
        Map<Long, MallProduct> productMap = productService.listByIds(productIds).stream()
                .collect(Collectors.toMap(MallProduct::getId, Function.identity()));
        Map<Long, MallProductAttrValue> skuMap = attrValueService.listByIds(skuIds).stream()
                .collect(Collectors.toMap(MallProductAttrValue::getId, Function.identity()));
        List<OrderItemDraft> items = new ArrayList<>();
        for (PreOrderLine line : lines) {
            if (line.getPayNum() == null || line.getPayNum() < 1) {
                throw new CheckedException("购买数量有误");
            }
            MallProduct product = productMap.get(line.getProductId());
            if (product == null || !Boolean.TRUE.equals(product.getIsShow())) {
                throw new CheckedException("商品已下架");
            }
            MallProductAttrValue sku = skuMap.get(line.getSkuId());
            if (sku == null || !line.getProductId().equals(sku.getProductId())) {
                throw new CheckedException("商品规格不存在");
            }
            if (!Boolean.TRUE.equals(sku.getIsShow())) {
                throw new CheckedException("该商品规格已下架");
            }
            if (sku.getStock() == null || sku.getStock() < line.getPayNum()) {
                throw new CheckedException("商品【" + product.getStoreName() + "】库存不足");
            }
            OrderItemDraft item = new OrderItemDraft();
            item.setProductId(product.getId());
            item.setSkuId(sku.getId());
            item.setProductName(product.getStoreName());
            item.setImage(StringUtils.hasText(sku.getImage()) ? sku.getImage() : product.getImage());
            item.setSku(sku.getSuk());
            item.setPrice(sku.getPrice() == null ? BigDecimal.ZERO : sku.getPrice());
            item.setPayNum(line.getPayNum());
            item.setWeight(sku.getWeight() == null ? BigDecimal.ZERO : sku.getWeight());
            item.setVolume(sku.getVolume() == null ? BigDecimal.ZERO : sku.getVolume());
            item.setTempId(product.getTempId());
            item.setCateId(product.getCateId());
            item.setSkuVersion(sku.getVersion());
            items.add(item);
        }
        applyMemberDiscount(userId, items);
        return items;
    }

    /** 普通商品按会员等级折扣计价；营销活动商品不参与会员折扣 */
    private void applyMemberDiscount(Long userId, List<OrderItemDraft> items) {
        MallUser user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }
        MallUserLevel level = levelService.levelForGrowth(user.getGrowth() == null ? 0 : user.getGrowth());
        int discount = level == null || level.getDiscount() == null ? 100 : level.getDiscount();
        if (discount >= 100 || discount <= 0) {
            return;
        }
        BigDecimal rate = BigDecimal.valueOf(discount)
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        for (OrderItemDraft item : items) {
            item.setPrice(item.getPrice().multiply(rate).setScale(2, RoundingMode.HALF_UP));
        }
    }

    private List<OrderItemDraft> loadSeckillItems(Long userId, List<PreOrderLine> lines) {
        LocalDateTime now = LocalDateTime.now();
        List<OrderItemDraft> items = new ArrayList<>();
        for (PreOrderLine line : lines) {
            if (line.getPayNum() == null || line.getPayNum() < 1) {
                throw new CheckedException("购买数量有误");
            }
            MallSeckill seckill = seckillService.getById(line.getSeckillId());
            if (seckill == null || !Integer.valueOf(1).equals(seckill.getStatus())) {
                throw new CheckedException("秒杀活动不存在或已结束");
            }
            if (seckill.getStartTime() != null && now.isBefore(seckill.getStartTime())) {
                throw new CheckedException("秒杀活动还未开始");
            }
            if (seckill.getStopTime() != null && now.isAfter(seckill.getStopTime())) {
                throw new CheckedException("秒杀活动已结束");
            }
            MallSeckillTime slot = seckillTimeService.getById(seckill.getTimeId());
            if (slot == null || !Boolean.TRUE.equals(slot.getStatus())
                    || !sessionActive(slot, now)) {
                throw new CheckedException("当前不在秒杀时段");
            }

            int maxNum = seckill.getNum() == null || seckill.getNum() <= 0 ? 1 : seckill.getNum();
            long todayCount = super.count(Wrappers.<MallOrder>lambdaQuery()
                    .eq(MallOrder::getUserId, userId)
                    .eq(MallOrder::getSeckillId, seckill.getId())
                    .eq(MallOrder::getIsDel, false)
                    .ge(MallOrder::getCreateTime, now.toLocalDate().atStartOfDay()));
            if (todayCount >= maxNum) {
                throw new CheckedException("今日秒杀参与次数已用完");
            }

            MallMarketingAttrValue activitySku = marketingSkuMapper.selectById(line.getSeckillSkuId());
            if (activitySku == null
                    || !Integer.valueOf(1).equals(activitySku.getActivityType())
                    || !seckill.getId().equals(activitySku.getActivityId())
                    || !Boolean.TRUE.equals(activitySku.getIsShow())) {
                throw new CheckedException("秒杀商品规格不存在");
            }
            int stock = activitySku.getStock() == null ? 0 : activitySku.getStock();
            int quota = activitySku.getQuota() == null ? stock : activitySku.getQuota();
            if (stock < line.getPayNum() || quota < line.getPayNum()) {
                throw new CheckedException("秒杀商品已抢完");
            }

            MallProduct product = productService.getById(seckill.getProductId());
            if (product == null || !Boolean.TRUE.equals(product.getIsShow())) {
                throw new CheckedException("商品已下架");
            }
            MallProductAttrValue masterSku = attrValueService.getOne(Wrappers.<MallProductAttrValue>lambdaQuery()
                    .eq(MallProductAttrValue::getProductId, product.getId())
                    .eq(MallProductAttrValue::getSuk, activitySku.getSuk())
                    .last("limit 1"), false);
            if (masterSku == null || !Boolean.TRUE.equals(masterSku.getIsShow())) {
                throw new CheckedException("商品规格已下架");
            }
            if (masterSku.getStock() == null || masterSku.getStock() < line.getPayNum()) {
                throw new CheckedException("商品库存不足");
            }

            OrderItemDraft item = new OrderItemDraft();
            item.setProductId(product.getId());
            item.setSkuId(masterSku.getId());
            item.setProductName(StringUtils.hasText(seckill.getTitle())
                    ? seckill.getTitle() : product.getStoreName());
            item.setImage(StringUtils.hasText(activitySku.getImage())
                    ? activitySku.getImage()
                    : (StringUtils.hasText(seckill.getImage()) ? seckill.getImage() : masterSku.getImage()));
            item.setSku(activitySku.getSuk());
            item.setPrice(activitySku.getPrice());
            item.setPayNum(line.getPayNum());
            item.setWeight(activitySku.getWeight() == null ? masterSku.getWeight() : activitySku.getWeight());
            item.setVolume(activitySku.getVolume() == null ? masterSku.getVolume() : activitySku.getVolume());
            item.setTempId(seckill.getTempId() == null ? product.getTempId() : seckill.getTempId());
            item.setCateId(product.getCateId());
            item.setSkuVersion(masterSku.getVersion());
            item.setSeckillId(seckill.getId());
            item.setSeckillSkuId(activitySku.getId());
            items.add(item);
        }
        return items;
    }

    private List<OrderItemDraft> loadBargainItems(Long userId, List<PreOrderLine> lines) {
        PreOrderLine line = lines.get(0);
        BargainOrderResult result = bargainUserService.validateForOrder(userId, line.getBargainUserId());
        if (!result.getBargainId().equals(line.getBargainId())) {
            throw new CheckedException("砍价活动不一致，请重新选择");
        }
        MallMarketingAttrValue activitySku = marketingSkuMapper.selectById(result.getActivitySkuId());
        if (activitySku == null || !Integer.valueOf(2).equals(activitySku.getActivityType())) {
            throw new CheckedException("砍价商品规格不存在");
        }
        OrderItemDraft item = buildActivityItem(result.getProductId(), result.getTitle(),
                result.getImage(), result.getTempId(), activitySku, line.getPayNum(), result.getPrice());
        item.setBargainId(result.getBargainId());
        item.setBargainUserId(result.getRecordId());
        item.setBargainSkuId(activitySku.getId());
        return List.of(item);
    }

    private List<OrderItemDraft> loadCombinationItems(Long userId, List<PreOrderLine> lines) {
        PreOrderLine line = lines.get(0);
        CombinationOrderResult result = combinationUserService.validateForOrder(userId,
                line.getCombinationId(), line.getCombinationSkuId(), line.getTeamId(),
                line.getPayNum());
        MallMarketingAttrValue activitySku = marketingSkuMapper.selectById(result.getActivitySkuId());
        if (activitySku == null || !Integer.valueOf(3).equals(activitySku.getActivityType())) {
            throw new CheckedException("拼团商品规格不存在");
        }
        OrderItemDraft item = buildActivityItem(result.getProductId(), result.getTitle(),
                result.getImage(), result.getTempId(), activitySku, line.getPayNum(), result.getPrice());
        item.setCombinationId(result.getCombinationId());
        item.setCombinationSkuId(result.getActivitySkuId());
        item.setTeamId(result.getTeamId());
        return List.of(item);
    }

    private List<OrderItemDraft> loadPointsItems(Long userId, List<PreOrderLine> lines) {
        PreOrderLine line = lines.get(0);
        PointsExchangeResult result = pointsService.validateForOrder(userId,
                line.getPointsGoodsId(), line.getPayNum());
        MallProduct product = productService.getById(result.getProductId());
        if (product == null || !Boolean.TRUE.equals(product.getIsShow())) {
            throw new CheckedException("商品已下架");
        }
        MallProductAttrValue sku = attrValueService.getById(result.getSkuId());
        if (sku == null || !Boolean.TRUE.equals(sku.getIsShow())) {
            throw new CheckedException("商品规格已下架");
        }
        if (sku.getStock() == null || sku.getStock() < line.getPayNum()) {
            throw new CheckedException("商品库存不足");
        }
        OrderItemDraft item = new OrderItemDraft();
        item.setProductId(product.getId());
        item.setSkuId(sku.getId());
        item.setProductName(result.getProductName());
        item.setImage(result.getImage());
        item.setSku(result.getSkuName());
        item.setPrice(result.getCashPrice() == null ? BigDecimal.ZERO : result.getCashPrice());
        item.setPayNum(line.getPayNum());
        item.setWeight(sku.getWeight());
        item.setVolume(sku.getVolume());
        item.setTempId(product.getTempId());
        item.setCateId(product.getCateId());
        item.setSkuVersion(sku.getVersion());
        item.setPointsGoodsId(result.getGoodsId());
        item.setPointsUsed(result.getPointsUsed());
        return List.of(item);
    }

    private OrderItemDraft buildActivityItem(Long productId, String title, String parentImage,
                                             Long tempId, MallMarketingAttrValue activitySku,
                                             int payNum, BigDecimal price) {
        MallProduct product = productService.getById(productId);
        if (product == null || !Boolean.TRUE.equals(product.getIsShow())) {
            throw new CheckedException("商品已下架");
        }
        MallProductAttrValue masterSku = attrValueService.getOne(Wrappers.<MallProductAttrValue>lambdaQuery()
                .eq(MallProductAttrValue::getProductId, productId)
                .eq(MallProductAttrValue::getSuk, activitySku.getSuk())
                .last("limit 1"), false);
        if (masterSku == null || !Boolean.TRUE.equals(masterSku.getIsShow())) {
            throw new CheckedException("商品规格已下架");
        }
        if (masterSku.getStock() == null || masterSku.getStock() < payNum) {
            throw new CheckedException("商品库存不足");
        }
        OrderItemDraft item = new OrderItemDraft();
        item.setProductId(productId);
        item.setSkuId(masterSku.getId());
        item.setProductName(StringUtils.hasText(title) ? title : product.getStoreName());
        item.setImage(StringUtils.hasText(activitySku.getImage())
                ? activitySku.getImage()
                : (StringUtils.hasText(parentImage) ? parentImage : masterSku.getImage()));
        item.setSku(activitySku.getSuk());
        item.setPrice(price);
        item.setPayNum(payNum);
        item.setWeight(activitySku.getWeight() == null ? masterSku.getWeight() : activitySku.getWeight());
        item.setVolume(activitySku.getVolume() == null ? masterSku.getVolume() : activitySku.getVolume());
        item.setTempId(tempId == null ? product.getTempId() : tempId);
        item.setCateId(product.getCateId());
        item.setSkuVersion(masterSku.getVersion());
        return item;
    }

    private boolean sessionActive(MallSeckillTime slot, LocalDateTime now) {
        int start = slot.getStartTime() == null ? 0 : slot.getStartTime();
        int end = slot.getEndTime() == null ? 0 : slot.getEndTime();
        int hour = now.getHour();
        if (start < end) {
            return hour >= start && hour < end;
        }
        if (start > end) {
            return hour >= start || hour < end;
        }
        return true;
    }

    private Amounts totalize(List<OrderItemDraft> items, Integer cityId) {
        return totalize(items, cityId, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    private Amounts totalize(List<OrderItemDraft> items, Integer cityId, BigDecimal couponDiscount) {
        return totalize(items, cityId, couponDiscount, BigDecimal.ZERO);
    }

    private Amounts totalize(List<OrderItemDraft> items, Integer cityId,
                             BigDecimal couponDiscount, BigDecimal fullReductionDiscount) {
        return totalize(items, cityId, couponDiscount, fullReductionDiscount, BigDecimal.ZERO);
    }

    private Amounts totalize(List<OrderItemDraft> items, Integer cityId,
                             BigDecimal couponDiscount, BigDecimal fullReductionDiscount,
                             BigDecimal pointsDiscount) {
        BigDecimal proTotal = BigDecimal.ZERO;
        int totalNum = 0;
        for (OrderItemDraft item : items) {
            proTotal = proTotal.add(item.getPrice().multiply(BigDecimal.valueOf(item.getPayNum())));
            totalNum += item.getPayNum();
        }
        proTotal = proTotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal coupon = couponDiscount == null ? BigDecimal.ZERO : couponDiscount;
        coupon = coupon.max(BigDecimal.ZERO).min(proTotal);
        BigDecimal full = fullReductionDiscount == null ? BigDecimal.ZERO : fullReductionDiscount;
        full = full.max(BigDecimal.ZERO).min(proTotal.subtract(coupon));
        BigDecimal availableAfterDiscounts = proTotal.subtract(coupon).subtract(full);
        BigDecimal points = pointsDiscount == null ? BigDecimal.ZERO : pointsDiscount;
        points = points.max(BigDecimal.ZERO).min(availableAfterDiscounts);
        BigDecimal postage = freightCalculator.calculate(items, cityId);
        BigDecimal payPrice = availableAfterDiscounts.subtract(points).add(postage)
                .setScale(2, RoundingMode.HALF_UP);
        if (payPrice.signum() < 0) {
            payPrice = BigDecimal.ZERO;
        }
        return new Amounts(totalNum, proTotal, postage, payPrice, coupon, full, points);
    }

    /** 计算下单积分抵扣：按抵扣比例和最高抵扣百分比限制，且不超过用户积分 */
    private PointsDeduct calculatePointsDeduct(Long userId, BigDecimal eligibleAmount,
                                               boolean requestUse, boolean activityOrder) {
        PointsRuleVo rule = pointsService.rule();
        boolean enabled = !activityOrder && rule != null && Boolean.TRUE.equals(rule.getDeductEnabled());
        int rate = rule == null || rule.getDeductRate() == null || rule.getDeductRate() <= 0
                ? 100 : rule.getDeductRate();
        int maxPercent = rule == null || rule.getDeductMaxPercent() == null
                ? 50 : Math.max(0, Math.min(100, rule.getDeductMaxPercent()));
        MallUser user = userMapper.selectById(userId);
        int integral = user == null || user.getIntegral() == null ? 0 : user.getIntegral();
        BigDecimal usable = eligibleAmount == null
                ? BigDecimal.ZERO : eligibleAmount.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        int maxPoints = 0;
        BigDecimal maxPrice = BigDecimal.ZERO;
        int pointsUsed = 0;
        BigDecimal pointsUsedPrice = BigDecimal.ZERO;
        if (enabled && integral > 0 && maxPercent > 0 && usable.signum() > 0) {
            BigDecimal maxDiscount = usable.multiply(BigDecimal.valueOf(maxPercent))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
            int pointsByEligible = usable.multiply(BigDecimal.valueOf(rate))
                    .setScale(0, RoundingMode.DOWN).intValue();
            int pointsByMax = maxDiscount.multiply(BigDecimal.valueOf(rate))
                    .setScale(0, RoundingMode.DOWN).intValue();
            maxPoints = Math.min(integral, Math.min(pointsByEligible, pointsByMax));
            if (maxPoints > 0) {
                maxPrice = BigDecimal.valueOf(maxPoints)
                        .divide(BigDecimal.valueOf(rate), 2, RoundingMode.DOWN);
                if (maxPrice.compareTo(usable) > 0) {
                    maxPrice = usable;
                    maxPoints = maxPrice.multiply(BigDecimal.valueOf(rate))
                            .setScale(0, RoundingMode.DOWN).intValue();
                }
                if (maxPoints <= 0) {
                    maxPrice = BigDecimal.ZERO;
                } else if (requestUse) {
                    pointsUsed = maxPoints;
                    pointsUsedPrice = maxPrice;
                }
            }
        }
        return new PointsDeduct(enabled, rate, maxPercent, integral,
                maxPoints, maxPrice, pointsUsed, pointsUsedPrice);
    }

    /** 普通订单匹配最优满减活动；活动订单不参与满减 */
    private FullReductionMatch matchFullReduction(List<OrderItemDraft> items, BigDecimal proTotal) {
        boolean activityOrder = items.stream().anyMatch(item ->
                item.getSeckillId() != null || item.getBargainId() != null
                        || item.getCombinationId() != null || item.getPointsGoodsId() != null);
        if (activityOrder || proTotal == null || proTotal.signum() <= 0) {
            return null;
        }
        FullReductionMatch best = null;
        for (MallFullReduction reduction : fullReductionService.listActive()) {
            BigDecimal eligible = eligibleAmount(reduction, items, proTotal);
            BigDecimal discount = fullReductionService.discountFor(reduction, eligible);
            if (discount.signum() > 0
                    && (best == null || discount.compareTo(best.discount()) > 0)) {
                best = new FullReductionMatch(reduction.getId(), reduction.getName(), discount);
            }
        }
        return best;
    }

    private BigDecimal eligibleAmount(MallFullReduction reduction, List<OrderItemDraft> items,
                                      BigDecimal proTotal) {
        int scopeType = reduction.getScopeType() == null ? 1 : reduction.getScopeType();
        if (scopeType == 1) {
            return proTotal;
        }
        List<String> scopeProductIds = new ArrayList<>();
        List<String> scopeCateIds = new ArrayList<>();
        String scopeIds = reduction.getScopeIds();
        if (StringUtils.hasText(scopeIds)) {
            for (String part : scopeIds.split(",")) {
                String value = part.trim();
                if (value.isEmpty()) {
                    continue;
                }
                if (scopeType == 3) {
                    scopeProductIds.add(value);
                } else {
                    scopeCateIds.add(value);
                }
            }
        }
        BigDecimal eligible = BigDecimal.ZERO;
        for (OrderItemDraft item : items) {
            boolean hit = false;
            if (scopeType == 3) {
                hit = item.getProductId() != null
                        && scopeProductIds.contains(String.valueOf(item.getProductId()));
            } else if (scopeType == 2 && StringUtils.hasText(item.getCateId())) {
                for (String cateId : item.getCateId().split(",")) {
                    if (scopeCateIds.contains(cateId.trim())) {
                        hit = true;
                        break;
                    }
                }
            }
            if (hit) {
                eligible = eligible.add(item.getPrice().multiply(BigDecimal.valueOf(item.getPayNum())));
            }
        }
        return eligible.setScale(2, RoundingMode.HALF_UP);
    }

    private OrderPreVo buildPreVo(Long userId, String preOrderNo, List<OrderItemDraft> items) {
        MallUserAddress address = addressService.getDefault(userId);
        Amounts base = totalize(items, address == null ? null : address.getCityId());
        FullReductionMatch fullReduction = matchFullReduction(items, base.proTotalPrice());
        Amounts amounts = totalize(items, address == null ? null : address.getCityId(),
                BigDecimal.ZERO, fullReduction == null ? BigDecimal.ZERO : fullReduction.discount());
        OrderPreVo vo = new OrderPreVo();
        vo.setPreOrderNo(preOrderNo);
        vo.setAddress(address);
        vo.setItems(items.stream().map(this::toItemVo).collect(Collectors.toList()));
        vo.setTotalNum(amounts.totalNum());
        vo.setProTotalPrice(amounts.proTotalPrice());
        vo.setTotalPostage(amounts.totalPostage());
        vo.setPayPrice(amounts.payPrice());
        vo.setCouponPrice(BigDecimal.ZERO);
        vo.setFullReductionPrice(amounts.fullReductionPrice());
        vo.setFullReductionName(fullReduction == null ? "" : fullReduction.name());
        boolean activityOrder = items.stream().anyMatch(item ->
                item.getSeckillId() != null || item.getBargainId() != null
                        || item.getCombinationId() != null || item.getPointsGoodsId() != null);
        BigDecimal pointsEligible = amounts.proTotalPrice()
                .subtract(amounts.fullReductionPrice())
                .max(BigDecimal.ZERO);
        PointsDeduct pointsDeduct = calculatePointsDeduct(userId, pointsEligible,
                false, activityOrder);
        vo.setDeductEnabled(pointsDeduct.enabled());
        vo.setDeductRate(pointsDeduct.rate());
        vo.setDeductMaxPercent(pointsDeduct.maxPercent());
        vo.setUserIntegral(pointsDeduct.userIntegral());
        vo.setMaxPointsUsable(pointsDeduct.maxPoints());
        vo.setMaxPointsDeductPrice(pointsDeduct.maxPrice());
        vo.setPointsDeduct(0);
        vo.setPointsDeductPrice(BigDecimal.ZERO);
        if (activityOrder) {
            vo.setCouponList(Collections.emptyList());
        } else {
            List<UserCouponVo> couponList = couponUserService.listForOrder(userId,
                    itemProductIds(items), itemCateIds(items), amounts.proTotalPrice());
            vo.setCouponList(couponList);
            UserCouponVo best = null;
            for (UserCouponVo coupon : couponList) {
                if (!Boolean.TRUE.equals(coupon.getUsable()) || coupon.getDiscount() == null
                        || coupon.getDiscount().signum() <= 0) {
                    continue;
                }
                if (best == null || coupon.getDiscount().compareTo(best.getDiscount()) > 0) {
                    best = coupon;
                }
            }
            if (best != null) {
                vo.setBestCouponId(best.getId());
                vo.setBestCouponName(best.getName());
                vo.setBestCouponDiscount(best.getDiscount());
            }
        }
        vo.setPayTypes(List.of(PAY_TYPE_YUE, PAY_TYPE_WEIXIN));
        return vo;
    }

    private List<Long> itemProductIds(List<OrderItemDraft> items) {
        List<Long> result = new ArrayList<>();
        for (OrderItemDraft item : items) {
            if (item.getProductId() != null && !result.contains(item.getProductId())) {
                result.add(item.getProductId());
            }
        }
        return result;
    }

    private List<String> itemCateIds(List<OrderItemDraft> items) {
        List<String> result = new ArrayList<>();
        for (OrderItemDraft item : items) {
            String cateId = item.getCateId();
            if (StringUtils.hasText(cateId) && !result.contains(cateId)) {
                result.add(cateId);
            }
        }
        return result;
    }

    private PreOrderCache requireCache(Long userId, String preOrderNo) {
        String key = preKey(userId, preOrderNo);
        String json = redis.opsForValue().get(key);
        if (!StringUtils.hasText(json)) {
            throw new CheckedException("预下单已失效，请重新选择商品");
        }
        PreOrderCache cache;
        try {
            cache = JSONUtil.toBean(json, PreOrderCache.class);
        } catch (Exception e) {
            throw new CheckedException("预下单已失效，请重新选择商品");
        }
        if (cache == null || cache.getLines() == null || cache.getLines().isEmpty()) {
            throw new CheckedException("预下单已失效，请重新选择商品");
        }
        return cache;
    }

    private String preKey(Long userId, String preOrderNo) {
        return PRE_ORDER_KEY + userId + ":" + preOrderNo;
    }

    // ==================== 库存 ====================

    private void deductSkuStock(OrderItemDraft item) {
        LambdaUpdateWrapper<MallProductAttrValue> luw = Wrappers.lambdaUpdate();
        luw.setSql("stock = stock - " + item.getPayNum());
        luw.setSql("version = version + 1");
        luw.eq(MallProductAttrValue::getId, item.getSkuId());
        if (item.getSkuVersion() != null) {
            luw.eq(MallProductAttrValue::getVersion, item.getSkuVersion());
        }
        luw.ge(MallProductAttrValue::getStock, item.getPayNum());
        if (attrValueMapper.update(null, luw) == 0) {
            throw new CheckedException("商品库存不足，请重新选择");
        }
    }

    private void deductProductStock(OrderItemDraft item) {
        LambdaUpdateWrapper<MallProduct> luw = Wrappers.lambdaUpdate();
        luw.setSql("stock = stock - " + item.getPayNum());
        luw.setSql("version = version + 1");
        luw.eq(MallProduct::getId, item.getProductId());
        luw.ge(MallProduct::getStock, item.getPayNum());
        if (productMapper.update(null, luw) == 0) {
            throw new CheckedException("商品库存不足，请重新选择");
        }
    }

    /**
     * 取消 / 退款共用：按订单明细回加 SKU 与商品汇总库存
     */
    private void rollbackStock(Long orderId) {
        List<MallOrderInfo> infos = orderInfoMapper.selectList(
                Wrappers.<MallOrderInfo>lambdaQuery().eq(MallOrderInfo::getOrderId, orderId));
        if (infos.isEmpty()) {
            throw new CheckedException("订单商品明细不存在");
        }
        for (MallOrderInfo info : infos) {
            rollbackStockOne(info.getProductId(), info.getSkuId(),
                    info.getPayNum() == null ? 0 : info.getPayNum());
        }
    }

    private void rollbackStockByItems(String refundItemsJson) {
        List<OrderRefundItem> items;
        try {
            items = JSONUtil.toList(refundItemsJson, OrderRefundItem.class);
        } catch (Exception e) {
            throw new CheckedException("退款商品明细解析失败");
        }
        if (items == null || items.isEmpty()) {
            throw new CheckedException("退款商品明细不存在");
        }
        for (OrderRefundItem item : items) {
            rollbackStockOne(item.getProductId(), item.getSkuId(),
                    item.getNum() == null ? 0 : item.getNum());
        }
    }

    private void rollbackStockOne(Long productId, Long skuId, int num) {
        if (num <= 0) {
            return;
        }
        LambdaUpdateWrapper<MallProductAttrValue> skuUpdate = Wrappers.lambdaUpdate();
        skuUpdate.setSql("stock = stock + " + num);
        skuUpdate.setSql("version = version + 1");
        skuUpdate.eq(MallProductAttrValue::getId, skuId);
        if (attrValueMapper.update(null, skuUpdate) == 0) {
            throw new CheckedException("商品库存回滚失败");
        }
        LambdaUpdateWrapper<MallProduct> productUpdate = Wrappers.lambdaUpdate();
        productUpdate.setSql("stock = stock + " + num);
        productUpdate.setSql("version = version + 1");
        productUpdate.eq(MallProduct::getId, productId);
        if (productMapper.update(null, productUpdate) == 0) {
            throw new CheckedException("商品库存回滚失败");
        }
    }

    // ==================== 查询与转换 ====================

    private MallOrder requireOwnOrder(Long userId, String orderNo) {
        MallOrder order = super.getOne(Wrappers.<MallOrder>lambdaQuery()
                .eq(MallOrder::getOrderNo, orderNo)
                .eq(MallOrder::getUserId, userId)
                .last("limit 1"), false);
        if (order == null || Boolean.TRUE.equals(order.getIsDel())
                || Boolean.TRUE.equals(order.getIsSystemDel())) {
            throw new CheckedException("订单不存在");
        }
        return order;
    }

    private MallOrder requireAdminOrder(String orderNo) {
        MallOrder order = super.getOne(Wrappers.<MallOrder>lambdaQuery()
                .eq(MallOrder::getOrderNo, orderNo)
                .last("limit 1"), false);
        if (order == null) {
            throw new CheckedException("订单不存在");
        }
        return order;
    }

    private void applyUserStatus(LambdaQueryWrapper<MallOrder> lqw, Integer type) {
        if (type == null) {
            return;
        }
        switch (type) {
            case 0 -> {
                lqw.eq(MallOrder::getPaid, false);
                lqw.eq(MallOrder::getStatus, 0);
                lqw.eq(MallOrder::getRefundStatus, 0);
            }
            case 1 -> {
                lqw.eq(MallOrder::getPaid, true);
                lqw.eq(MallOrder::getStatus, 0);
                lqw.eq(MallOrder::getRefundStatus, 0);
            }
            case 2 -> {
                lqw.eq(MallOrder::getPaid, true);
                lqw.eq(MallOrder::getStatus, 1);
                lqw.eq(MallOrder::getRefundStatus, 0);
            }
            case 3 -> {
                lqw.eq(MallOrder::getPaid, true);
                lqw.eq(MallOrder::getStatus, 2);
                lqw.eq(MallOrder::getRefundStatus, 0);
            }
            case 4 -> {
                lqw.eq(MallOrder::getPaid, true);
                lqw.eq(MallOrder::getStatus, 3);
                lqw.eq(MallOrder::getRefundStatus, 0);
            }
            case -1 -> {
                lqw.eq(MallOrder::getPaid, true);
                lqw.in(MallOrder::getRefundStatus, 1, 3, 4, 5);
            }
            case -2 -> {
                lqw.eq(MallOrder::getPaid, true);
                lqw.eq(MallOrder::getRefundStatus, 2);
            }
            case -3 -> {
                lqw.eq(MallOrder::getPaid, true);
                lqw.in(MallOrder::getRefundStatus, 1, 2, 3, 4, 5);
            }
            default -> throw new CheckedException("订单状态有误");
        }
    }

    private void baseFilters(LambdaQueryWrapper<MallOrder> lqw, AdminOrderPageQuery query,
                             List<Long> userIds) {
        lqw.eq(MallOrder::getIsSystemDel, false);
        if (StringUtils.hasText(query.getOrderNo())) {
            lqw.like(MallOrder::getOrderNo, query.getOrderNo().trim());
        }
        if (StringUtils.hasText(query.getDeliveryId())) {
            lqw.like(MallOrder::getDeliveryId, query.getDeliveryId().trim());
        }
        if (userIds != null) {
            lqw.in(MallOrder::getUserId, userIds);
        }
        if (StringUtils.hasText(query.getDateLimit())) {
            String[] parts = query.getDateLimit().split(",");
            if (parts.length < 2) {
                throw new CheckedException("时间格式有误");
            }
            LocalDate start;
            LocalDate end;
            try {
                start = LocalDate.parse(parts[0].trim());
                end = LocalDate.parse(parts[1].trim());
            } catch (DateTimeParseException e) {
                throw new CheckedException("时间格式有误");
            }
            if (start.isAfter(end)) {
                throw new CheckedException("开始时间不能大于结束时间");
            }
            lqw.ge(MallOrder::getCreateTime, start.atStartOfDay());
            lqw.le(MallOrder::getCreateTime, end.atTime(LocalTime.MAX));
        }
    }

    private void applyAdminStatus(LambdaQueryWrapper<MallOrder> lqw, String status) {
        if (!StringUtils.hasText(status) || "all".equals(status)) {
            return;
        }
        switch (status) {
            case "unPaid" -> {
                lqw.eq(MallOrder::getPaid, false);
                lqw.eq(MallOrder::getStatus, 0);
                lqw.eq(MallOrder::getRefundStatus, 0);
                lqw.eq(MallOrder::getIsDel, false);
            }
            case "notShipped" -> {
                lqw.eq(MallOrder::getPaid, true);
                lqw.eq(MallOrder::getStatus, 0);
                lqw.eq(MallOrder::getRefundStatus, 0);
                lqw.eq(MallOrder::getIsDel, false);
            }
            case "spike" -> {
                lqw.eq(MallOrder::getPaid, true);
                lqw.eq(MallOrder::getStatus, 1);
                lqw.eq(MallOrder::getRefundStatus, 0);
                lqw.eq(MallOrder::getIsDel, false);
            }
            case "bargain" -> {
                lqw.eq(MallOrder::getPaid, true);
                lqw.eq(MallOrder::getStatus, 2);
                lqw.eq(MallOrder::getRefundStatus, 0);
                lqw.eq(MallOrder::getIsDel, false);
            }
            case "complete" -> {
                lqw.eq(MallOrder::getPaid, true);
                lqw.eq(MallOrder::getStatus, 3);
                lqw.eq(MallOrder::getRefundStatus, 0);
                lqw.eq(MallOrder::getIsDel, false);
            }
            case "refunding" -> {
                lqw.eq(MallOrder::getPaid, true);
                lqw.in(MallOrder::getRefundStatus, 1, 3);
                lqw.eq(MallOrder::getIsDel, false);
            }
            case "refunded" -> {
                lqw.eq(MallOrder::getPaid, true);
                lqw.eq(MallOrder::getRefundStatus, 2);
                lqw.eq(MallOrder::getIsDel, false);
            }
            case "deleted" -> lqw.eq(MallOrder::getIsDel, true);
            default -> throw new CheckedException("未知的订单状态");
        }
    }

    private int countByStatus(AdminOrderPageQuery query, List<Long> userIds, String status) {
        LambdaQueryWrapper<MallOrder> lqw = Wrappers.lambdaQuery();
        baseFilters(lqw, query, userIds);
        applyAdminStatus(lqw, status);
        return (int) super.count(lqw);
    }

    /**
     * 用户搜索：先在 mall_user 中解析出用户 ID（租户隔离、逻辑删除由 MyBatis-Plus 处理），再过滤订单
     */
    private List<Long> resolveUserIds(AdminOrderPageQuery query) {
        if (!StringUtils.hasText(query.getContent())) {
            return null;
        }
        String searchType = StringUtils.hasText(query.getSearchType())
                ? query.getSearchType() : "all";
        String keyword = query.getContent().trim();
        LambdaQueryWrapper<MallUser> lqw = Wrappers.lambdaQuery();
        lqw.select(MallUser::getId);
        switch (searchType) {
            case "uid" -> {
                try {
                    lqw.eq(MallUser::getId, Long.valueOf(keyword));
                } catch (NumberFormatException e) {
                    throw new CheckedException("用户ID格式有误");
                }
            }
            case "nickname" -> lqw.like(MallUser::getNickname, keyword);
            case "phone" -> lqw.like(MallUser::getPhone, keyword);
            default -> lqw.and(w -> w.like(MallUser::getNickname, keyword)
                    .or().like(MallUser::getPhone, keyword)
                    .or().like(MallUser::getId, keyword));
        }
        return userMapper.selectList(lqw).stream().map(MallUser::getId).toList();
    }

    private IPage<OrderVo> toVoPage(IPage<MallOrder> result) {
        Page<OrderVo> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(toVoList(result.getRecords()));
        return voPage;
    }

    private List<OrderVo> toVoList(List<MallOrder> orders) {
        if (orders.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> orderIds = orders.stream().map(MallOrder::getId).toList();
        Map<Long, List<OrderItemVo>> itemMap = loadItemsByOrderIds(orderIds);
        List<Long> userIds = orders.stream().map(MallOrder::getUserId).distinct().toList();
        Map<Long, MallUser> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(MallUser::getId, Function.identity()));
        return orders.stream().map(order -> toVo(order, itemMap, userMap))
                .collect(Collectors.toList());
    }

    private OrderVo toVo(MallOrder order, Map<Long, List<OrderItemVo>> itemMap,
                         Map<Long, MallUser> userMap) {
        OrderVo vo = new OrderVo();
        BeanUtils.copyProperties(order, vo);
        if (StringUtils.hasText(order.getRefundItemsJson())) {
            try {
                vo.setRefundItems(JSONUtil.toList(order.getRefundItemsJson(), OrderRefundItem.class));
            } catch (Exception ignored) {
                // 退款明细解析失败不影响订单主信息
            }
        }
        vo.setStatusStr(statusVo(order));
        vo.setPayTypeStr(payTypeText(order.getPayType()));
        if (itemMap == null) {
            itemMap = loadItemsByOrderIds(List.of(order.getId()));
        }
        vo.setItems(itemMap.getOrDefault(order.getId(), Collections.emptyList()));
        if (userMap != null) {
            MallUser user = userMap.get(order.getUserId());
            if (user != null) {
                vo.setNickname(user.getNickname());
                vo.setPhone(user.getPhone());
            }
        } else {
            MallUser user = userMapper.selectById(order.getUserId());
            if (user != null) {
                vo.setNickname(user.getNickname());
                vo.setPhone(user.getPhone());
            }
        }
        return vo;
    }

    private Map<Long, List<OrderItemVo>> loadItemsByOrderIds(List<Long> orderIds) {
        if (orderIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<MallOrderInfo> infos = orderInfoMapper.selectList(
                Wrappers.<MallOrderInfo>lambdaQuery()
                        .in(MallOrderInfo::getOrderId, orderIds)
                        .orderByAsc(MallOrderInfo::getId));
        Map<Long, List<OrderItemVo>> map = new LinkedHashMap<>();
        for (MallOrderInfo info : infos) {
            map.computeIfAbsent(info.getOrderId(), key -> new ArrayList<>())
                    .add(toItemVo(info));
        }
        return map;
    }

    private OrderItemVo toItemVo(OrderItemDraft item) {
        OrderItemVo vo = new OrderItemVo();
        vo.setProductId(item.getProductId());
        vo.setSkuId(item.getSkuId());
        vo.setProductName(item.getProductName());
        vo.setImage(item.getImage());
        vo.setSku(item.getSku());
        vo.setPrice(item.getPrice());
        vo.setPayNum(item.getPayNum());
        vo.setWeight(item.getWeight());
        vo.setVolume(item.getVolume());
        return vo;
    }

    private OrderItemVo toItemVo(MallOrderInfo info) {
        OrderItemVo vo = new OrderItemVo();
        BeanUtils.copyProperties(info, vo);
        return vo;
    }

    private OrderStatusVo statusVo(MallOrder order) {
        if (Boolean.TRUE.equals(order.getIsDel()) || Boolean.TRUE.equals(order.getIsSystemDel())) {
            return new OrderStatusVo("deleted", "已删除");
        }
        if (Integer.valueOf(1).equals(order.getRefundStatus())) {
            return new OrderStatusVo("applyRefunding", "申请退款");
        }
        if (Integer.valueOf(4).equals(order.getRefundStatus())) {
            return new OrderStatusVo("applyRefunding", "待退货");
        }
        if (Integer.valueOf(5).equals(order.getRefundStatus())) {
            return new OrderStatusVo("refunding", "退货待收货");
        }
        if (Integer.valueOf(3).equals(order.getRefundStatus())) {
            return new OrderStatusVo("refunding", "退款中");
        }
        if (Integer.valueOf(2).equals(order.getRefundStatus())) {
            return new OrderStatusVo("refunded", "已退款");
        }
        if (!Boolean.TRUE.equals(order.getPaid())) {
            return new OrderStatusVo("unPaid", "未支付");
        }
        return switch (order.getStatus() == null ? 0 : order.getStatus()) {
            case 0 -> new OrderStatusVo("notShipped", "未发货");
            case 1 -> new OrderStatusVo("spike", "待收货");
            case 2 -> new OrderStatusVo("bargain", "待评价");
            case 3 -> new OrderStatusVo("complete", "交易完成");
            default -> new OrderStatusVo("", "");
        };
    }

    private String payTypeText(String payType) {
        if (!StringUtils.hasText(payType)) {
            return "-";
        }
        return switch (payType) {
            case PAY_TYPE_YUE -> "余额支付";
            case PAY_TYPE_WEIXIN -> "微信支付";
            case "points" -> "积分兑换";
            default -> "其他支付";
        };
    }

    private void orderLog(Long orderId, String changeType, String changeMessage) {
        MallOrderStatus status = new MallOrderStatus();
        status.setOrderId(orderId);
        status.setChangeType(changeType);
        status.setChangeMessage(changeMessage);
        orderStatusMapper.insert(status);
    }

    /**
     * 事务提交后执行（佣金等后置任务失败不回滚订单主流程）
     */
    private void afterCommit(Runnable action) {
        Runnable safeAction = () -> {
            try {
                action.run();
            } catch (Exception e) {
                log.error("订单后置任务执行失败", e);
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    safeAction.run();
                }
            });
        } else {
            safeAction.run();
        }
    }

    private String generateOrderNo() {
        return "order" + LocalDateTime.now().format(ORDER_NO_FORMATTER)
                + String.format("%06d", ThreadLocalRandom.current().nextInt(1000000));
    }

    private record Amounts(int totalNum, BigDecimal proTotalPrice,
                           BigDecimal totalPostage, BigDecimal payPrice,
                           BigDecimal couponPrice, BigDecimal fullReductionPrice,
                           BigDecimal pointsDeductPrice) {
    }

    private record PointsDeduct(boolean enabled, int rate, int maxPercent,
                                int userIntegral, int maxPoints, BigDecimal maxPrice,
                                int pointsUsed, BigDecimal pointsUsedPrice) {
    }

    private record FullReductionMatch(Long id, String name, BigDecimal discount) {
    }
}