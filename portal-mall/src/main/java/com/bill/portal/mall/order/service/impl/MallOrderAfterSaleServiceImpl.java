package com.bill.portal.mall.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.finance.service.IMallBrokerageService;
import com.bill.portal.mall.marketing.service.IMallBargainUserService;
import com.bill.portal.mall.marketing.service.IMallCombinationUserService;
import com.bill.portal.mall.marketing.service.IMallCouponUserService;
import com.bill.portal.mall.marketing.service.IMallSeckillService;
import com.bill.portal.mall.order.dto.OrderRefundItem;
import com.bill.portal.mall.order.entity.MallOrder;
import com.bill.portal.mall.order.entity.MallOrderInfo;
import com.bill.portal.mall.order.entity.MallOrderRefund;
import com.bill.portal.mall.order.entity.MallOrderRefundItem;
import com.bill.portal.mall.order.entity.MallOrderStatus;
import com.bill.portal.mall.order.mapper.MallOrderInfoMapper;
import com.bill.portal.mall.order.mapper.MallOrderMapper;
import com.bill.portal.mall.order.mapper.MallOrderRefundItemMapper;
import com.bill.portal.mall.order.mapper.MallOrderRefundMapper;
import com.bill.portal.mall.order.mapper.MallOrderStatusMapper;
import com.bill.portal.mall.order.req.OrderRefundApplyReq;
import com.bill.portal.mall.order.service.IMallOrderAfterSaleService;
import com.bill.portal.mall.order.vo.OrderRefundVo;
import com.bill.portal.mall.pay.service.MallWechatPayService;
import com.bill.portal.mall.pay.service.MallWxSubscribeService;
import com.bill.portal.mall.points.service.IMallPointsService;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.entity.MallProductAttrValue;
import com.bill.portal.mall.product.mapper.MallProductAttrValueMapper;
import com.bill.portal.mall.product.mapper.MallProductMapper;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.entity.MallUserBill;
import com.bill.portal.mall.user.mapper.MallUserBillMapper;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import com.bill.portal.mall.user.service.IMallUserGrowthService;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单售后单 Service 实现：支持同一订单按商品项/数量多次申请部分退款。
 */
@Service
@RequiredArgsConstructor
public class MallOrderAfterSaleServiceImpl extends ServiceImpl<MallOrderRefundMapper, MallOrderRefund>
        implements IMallOrderAfterSaleService {

    private static final int STATUS_PENDING = 0;
    private static final int STATUS_WAIT_RETURN = 1;
    private static final int STATUS_WAIT_RECEIVE = 2;
    private static final int STATUS_REFUNDING = 3;
    private static final int STATUS_REFUNDED = 4;
    private static final int STATUS_REJECTED = 5;
    private static final int STATUS_CLOSED = 6;

    private static final DateTimeFormatter NO_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final MallOrderMapper orderMapper;
    private final MallOrderInfoMapper orderInfoMapper;
    private final MallOrderStatusMapper orderStatusMapper;
    private final MallOrderRefundItemMapper refundItemMapper;
    private final MallUserMapper userMapper;
    private final MallUserBillMapper userBillMapper;
    private final MallProductMapper productMapper;
    private final MallProductAttrValueMapper attrValueMapper;
    private final MallWechatPayService wechatPayService;
    private final MallWxSubscribeService subscribeService;
    private final IMallCouponUserService couponUserService;
    private final IMallSeckillService seckillService;
    private final IMallBargainUserService bargainUserService;
    private final IMallCombinationUserService combinationUserService;
    private final IMallPointsService pointsService;
    private final IMallUserGrowthService growthService;
    private final IMallBrokerageService brokerageService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderRefundVo userCreate(Long userId, String orderNo, OrderRefundApplyReq req) {
        MallOrder order = requireUserOrder(userId, orderNo);
        if (!Boolean.TRUE.equals(order.getPaid())) {
            throw new CheckedException("订单未支付，无法申请售后");
        }
        if (Integer.valueOf(2).equals(order.getRefundStatus())) {
            throw new CheckedException("订单已全额退款");
        }
        if (Integer.valueOf(1).equals(order.getRefundStatus())
                || Integer.valueOf(3).equals(order.getRefundStatus())
                || Integer.valueOf(4).equals(order.getRefundStatus())
                || Integer.valueOf(5).equals(order.getRefundStatus())) {
            throw new CheckedException("订单正在退款处理中");
        }
        long active = super.count(Wrappers.<MallOrderRefund>lambdaQuery()
                .eq(MallOrderRefund::getOrderId, order.getId())
                .in(MallOrderRefund::getStatus, STATUS_PENDING, STATUS_WAIT_RETURN,
                        STATUS_WAIT_RECEIVE, STATUS_REFUNDING));
        if (active > 0) {
            throw new CheckedException("该订单有售后正在处理中，请等待处理完成后再申请");
        }
        int refundType = req.getRefundType() == null ? 1 : req.getRefundType();
        if (refundType != 1 && refundType != 2) {
            throw new CheckedException("退款类型不正确");
        }
        if (req.getItems() == null || req.getItems().isEmpty()) {
            throw new CheckedException("请选择退款商品");
        }
        List<MallOrderInfo> orderInfos = orderInfoMapper.selectList(
                Wrappers.<MallOrderInfo>lambdaQuery().eq(MallOrderInfo::getOrderId, order.getId()));
        if (orderInfos.isEmpty()) {
            throw new CheckedException("订单商品明细不存在");
        }
        Map<Long, MallOrderInfo> infoMap = new LinkedHashMap<>();
        for (MallOrderInfo info : orderInfos) {
            infoMap.put(info.getId(), info);
        }
        Map<Long, Integer> refundedQtyMap = loadRefundedQty(order.getId());
        Map<Long, Integer> numMap = new LinkedHashMap<>();
        for (OrderRefundItem reqItem : req.getItems()) {
            Long infoId = reqItem.getOrderInfoId();
            MallOrderInfo info = infoId == null ? null : infoMap.get(infoId);
            if (info == null) {
                throw new CheckedException("退款商品不属于该订单");
            }
            int num = reqItem.getNum() == null ? 0 : reqItem.getNum();
            if (num <= 0) {
                throw new CheckedException("退款数量必须大于0");
            }
            int refunded = refundedQtyMap.getOrDefault(infoId, 0);
            int remain = (info.getPayNum() == null ? 0 : info.getPayNum()) - refunded;
            if (remain <= 0) {
                throw new CheckedException("商品「" + info.getProductName() + "」已全部退款");
            }
            if (num > remain) {
                throw new CheckedException("商品「" + info.getProductName() + "」最多可退" + remain + "件");
            }
            if (numMap.containsKey(infoId)) {
                throw new CheckedException("退款商品重复");
            }
            numMap.put(infoId, num);
        }
        boolean allRemaining = true;
        for (MallOrderInfo info : orderInfos) {
            int refunded = refundedQtyMap.getOrDefault(info.getId(), 0);
            int remain = (info.getPayNum() == null ? 0 : info.getPayNum()) - refunded;
            int reqNum = numMap.getOrDefault(info.getId(), 0);
            if (remain > 0 && reqNum != remain) {
                allRemaining = false;
            }
        }
        BigDecimal alreadyRefundedAmount = loadRefundedAmount(order.getId());
        BigDecimal payPrice = order.getPayPrice() == null ? BigDecimal.ZERO : order.getPayPrice();
        BigDecimal proTotal = order.getProTotalPrice() == null
                ? BigDecimal.ZERO : order.getProTotalPrice();
        BigDecimal ratio = proTotal.signum() > 0
                ? payPrice.divide(proTotal, 6, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        BigDecimal recordAmount;
        List<OrderRefundItem> resultItems = new ArrayList<>();
        if (allRemaining) {
            recordAmount = payPrice.subtract(alreadyRefundedAmount);
        } else {
            BigDecimal sum = BigDecimal.ZERO;
            for (MallOrderInfo info : orderInfos) {
                Integer num = numMap.get(info.getId());
                if (num == null) {
                    continue;
                }
                BigDecimal price = info.getPrice() == null ? BigDecimal.ZERO : info.getPrice();
                BigDecimal itemAmount = price.multiply(BigDecimal.valueOf(num))
                        .multiply(ratio).setScale(2, RoundingMode.HALF_UP);
                sum = sum.add(itemAmount);
                OrderRefundItem item = toRefundItem(info, num, itemAmount);
                resultItems.add(item);
            }
            recordAmount = sum.min(payPrice.subtract(alreadyRefundedAmount));
        }
        if (recordAmount == null || recordAmount.signum() <= 0) {
            throw new CheckedException("退款金额必须大于0");
        }
        if (!allRemaining) {
            // 按商品金额比例计算，避免超出剩余可退金额
        } else {
            // 全退剩余商品时，按各项商品价格比例分摊本次退款金额，尾差放入最后一项
            BigDecimal sumPrice = BigDecimal.ZERO;
            for (MallOrderInfo info : orderInfos) {
                Integer num = numMap.get(info.getId());
                if (num == null) {
                    continue;
                }
                sumPrice = sumPrice.add(info.getPrice().multiply(BigDecimal.valueOf(num)));
            }
            BigDecimal allocated = BigDecimal.ZERO;
            List<MallOrderInfo> selected = new ArrayList<>();
            for (MallOrderInfo info : orderInfos) {
                if (numMap.containsKey(info.getId())) {
                    selected.add(info);
                }
            }
            for (int i = 0; i < selected.size(); i++) {
                MallOrderInfo info = selected.get(i);
                int num = numMap.get(info.getId());
                BigDecimal itemAmount;
                if (i == selected.size() - 1) {
                    itemAmount = recordAmount.subtract(allocated).setScale(2, RoundingMode.HALF_UP);
                } else if (sumPrice.signum() > 0) {
                    itemAmount = info.getPrice().multiply(BigDecimal.valueOf(num))
                            .multiply(recordAmount)
                            .divide(sumPrice, 2, RoundingMode.HALF_UP);
                } else {
                    itemAmount = BigDecimal.ZERO;
                }
                allocated = allocated.add(itemAmount);
                resultItems.add(toRefundItem(info, num, itemAmount));
            }
        }
        MallOrderRefund refund = new MallOrderRefund();
        refund.setRefundNo(generateRefundNo());
        refund.setOrderId(order.getId());
        refund.setOrderNo(order.getOrderNo());
        refund.setUserId(userId);
        refund.setRefundType(refundType);
        refund.setStatus(STATUS_PENDING);
        refund.setAmount(recordAmount);
        refund.setReason(req.getRefundReasonWap());
        refund.setExplainText(req.getRefundReasonWapExplain());
        refund.setImages(req.getRefundReasonWapImg());
        refund.setReturnDeliveryName("");
        refund.setReturnDeliveryId("");
        refund.setAdminRemark("");
        refund.setPayType(order.getPayType());
        refund.setPlatformRefundNo("");
        super.save(refund);
        for (OrderRefundItem item : resultItems) {
            MallOrderRefundItem entity = new MallOrderRefundItem();
            entity.setRefundId(refund.getId());
            entity.setOrderInfoId(item.getOrderInfoId());
            entity.setProductId(item.getProductId());
            entity.setSkuId(item.getSkuId());
            entity.setProductName(item.getProductName());
            entity.setImage(item.getImage());
            entity.setSku(item.getSku());
            entity.setPrice(item.getPrice());
            entity.setNum(item.getNum());
            entity.setAmount(item.getAmount());
            refundItemMapper.insert(entity);
        }
        // 兼容订单级展示字段
        orderMapper.update(null, Wrappers.<MallOrder>lambdaUpdate()
                .set(MallOrder::getRefundStatus, 1)
                .set(MallOrder::getRefundType, refundType)
                .set(MallOrder::getRefundApplyAmount, recordAmount)
                .set(MallOrder::getRefundItemsJson, JSONUtil.toJsonStr(resultItems))
                .set(MallOrder::getRefundReasonTime, LocalDateTime.now())
                .set(MallOrder::getRefundReasonWap, req.getRefundReasonWap())
                .set(MallOrder::getRefundReasonWapExplain, req.getRefundReasonWapExplain())
                .set(MallOrder::getRefundReasonWapImg, req.getRefundReasonWapImg())
                .set(MallOrder::getRefundReason, ""));
        orderLog(order.getId(), "apply_after_sale",
                "用户申请售后（" + (refundType == 2 ? "退货退款" : "仅退款") + "），金额"
                        + recordAmount.toPlainString() + "元，单号" + refund.getRefundNo());
        return toVo(refund);
    }

    @Override
    public List<OrderRefundVo> userList(Long userId, String orderNo) {
        List<MallOrderRefund> list = super.list(Wrappers.<MallOrderRefund>lambdaQuery()
                .eq(MallOrderRefund::getUserId, userId)
                .eq(MallOrderRefund::getOrderNo, orderNo)
                .orderByDesc(MallOrderRefund::getId));
        List<OrderRefundVo> result = new ArrayList<>();
        for (MallOrderRefund refund : list) {
            result.add(toVo(refund));
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void userSubmitReturn(Long userId, Long refundId, String deliveryName, String deliveryId) {
        MallOrderRefund refund = requireRefund(refundId);
        if (!refund.getUserId().equals(userId)) {
            throw new CheckedException("售后单不存在");
        }
        if (!Integer.valueOf(2).equals(refund.getRefundType())
                || !Integer.valueOf(STATUS_WAIT_RETURN).equals(refund.getStatus())) {
            throw new CheckedException("当前售后单无需填写退货物流");
        }
        if (!StringUtils.hasText(deliveryName) || !StringUtils.hasText(deliveryId)) {
            throw new CheckedException("请填写退货物流信息");
        }
        LambdaUpdateWrapper<MallOrderRefund> luw = Wrappers.lambdaUpdate();
        luw.set(MallOrderRefund::getStatus, STATUS_WAIT_RECEIVE);
        luw.set(MallOrderRefund::getReturnDeliveryName, deliveryName.trim());
        luw.set(MallOrderRefund::getReturnDeliveryId, deliveryId.trim());
        luw.set(MallOrderRefund::getReturnDeliveryTime, LocalDateTime.now());
        luw.eq(MallOrderRefund::getId, refundId);
        luw.eq(MallOrderRefund::getStatus, STATUS_WAIT_RETURN);
        if (!super.update(luw)) {
            throw new CheckedException("售后单状态已变化，请刷新后重试");
        }
        orderMapper.update(null, Wrappers.<MallOrder>lambdaUpdate()
                .set(MallOrder::getRefundStatus, 5)
                .set(MallOrder::getRefundReturnDeliveryName, deliveryName.trim())
                .set(MallOrder::getRefundReturnDeliveryId, deliveryId.trim())
                .set(MallOrder::getRefundReturnTime, LocalDateTime.now())
                .eq(MallOrder::getId, refund.getOrderId()));
        orderLog(refund.getOrderId(), "refund_return_delivery",
                "买家已退货：" + deliveryName.trim() + " " + deliveryId.trim());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void userCancel(Long userId, Long refundId) {
        MallOrderRefund refund = requireRefund(refundId);
        if (!refund.getUserId().equals(userId)) {
            throw new CheckedException("售后单不存在");
        }
        if (!Integer.valueOf(STATUS_PENDING).equals(refund.getStatus())) {
            throw new CheckedException("当前售后单不可取消");
        }
        super.update(null, Wrappers.<MallOrderRefund>lambdaUpdate()
                .set(MallOrderRefund::getStatus, STATUS_CLOSED)
                .eq(MallOrderRefund::getId, refundId)
                .eq(MallOrderRefund::getStatus, STATUS_PENDING));
        resetOrderRefundStatus(refund.getOrderId());
        orderLog(refund.getOrderId(), "after_sale_cancel", "用户取消售后单：" + refund.getRefundNo());
    }

    @Override
    public IPage<OrderRefundVo> adminPage(Page<MallOrderRefund> page, String refundNo,
                                          String orderNo, Integer status) {
        LambdaQueryWrapper<MallOrderRefund> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.hasText(refundNo), MallOrderRefund::getRefundNo, refundNo);
        lqw.eq(StringUtils.hasText(orderNo), MallOrderRefund::getOrderNo, orderNo);
        lqw.eq(status != null, MallOrderRefund::getStatus, status);
        lqw.orderByDesc(MallOrderRefund::getId);
        IPage<MallOrderRefund> result = super.page(page, lqw);
        Page<OrderRefundVo> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<OrderRefundVo> records = new ArrayList<>();
        for (MallOrderRefund refund : result.getRecords()) {
            records.add(toVo(refund));
        }
        voPage.setRecords(records);
        return voPage;
    }

    @Override
    public OrderRefundVo adminDetail(Long id) {
        return toVo(requireRefund(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminAgreeReturn(Long id) {
        MallOrderRefund refund = requireRefund(id);
        if (!Integer.valueOf(2).equals(refund.getRefundType())
                || !Integer.valueOf(STATUS_PENDING).equals(refund.getStatus())) {
            throw new CheckedException("当前售后单不是待处理的退货退款申请");
        }
        if (!super.update(Wrappers.<MallOrderRefund>lambdaUpdate()
                .set(MallOrderRefund::getStatus, STATUS_WAIT_RETURN)
                .set(MallOrderRefund::getAuditTime, LocalDateTime.now())
                .eq(MallOrderRefund::getId, id)
                .eq(MallOrderRefund::getStatus, STATUS_PENDING))) {
            throw new CheckedException("售后单状态已变化，请刷新后重试");
        }
        orderMapper.update(null, Wrappers.<MallOrder>lambdaUpdate()
                .set(MallOrder::getRefundStatus, 4)
                .eq(MallOrder::getId, refund.getOrderId()));
        orderLog(refund.getOrderId(), "refund_agree_return",
                "商家同意退货，等待买家填写退货物流（售后单：" + refund.getRefundNo() + "）");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminReject(Long id, String remark) {
        MallOrderRefund refund = requireRefund(id);
        if (!Integer.valueOf(STATUS_PENDING).equals(refund.getStatus())
                && !Integer.valueOf(STATUS_WAIT_RETURN).equals(refund.getStatus())
                && !Integer.valueOf(STATUS_WAIT_RECEIVE).equals(refund.getStatus())) {
            throw new CheckedException("当前售后单不可拒绝");
        }
        if (!super.update(Wrappers.<MallOrderRefund>lambdaUpdate()
                .set(MallOrderRefund::getStatus, STATUS_REJECTED)
                .set(MallOrderRefund::getAdminRemark, remark == null ? "" : remark)
                .set(MallOrderRefund::getAuditTime, LocalDateTime.now())
                .eq(MallOrderRefund::getId, id)
                .in(MallOrderRefund::getStatus, STATUS_PENDING, STATUS_WAIT_RETURN, STATUS_WAIT_RECEIVE))) {
            throw new CheckedException("售后单状态已变化，请刷新后重试");
        }
        resetOrderRefundStatus(refund.getOrderId());
        orderLog(refund.getOrderId(), "refund_refuse",
                "售后拒绝：" + (remark == null ? "" : remark) + "（售后单：" + refund.getRefundNo() + "）");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminRefund(Long id, String remark) {
        MallOrderRefund refund = requireRefund(id);
        if (Integer.valueOf(STATUS_REFUNDED).equals(refund.getStatus())
                || Integer.valueOf(STATUS_REFUNDING).equals(refund.getStatus())) {
            throw new CheckedException("该售后单已退款或退款处理中");
        }
        if (Integer.valueOf(2).equals(refund.getRefundType())) {
            if (!Integer.valueOf(STATUS_WAIT_RECEIVE).equals(refund.getStatus())) {
                throw new CheckedException("退货退款需买家填写退货物流后再退款");
            }
        } else if (!Integer.valueOf(STATUS_PENDING).equals(refund.getStatus())) {
            throw new CheckedException("当前售后单状态不可退款");
        }
        MallOrder order = orderMapper.selectById(refund.getOrderId());
        if (order == null || !Boolean.TRUE.equals(order.getPaid())) {
            throw new CheckedException("订单不存在或未支付");
        }
        BigDecimal amount = refund.getAmount();
        if (amount == null || amount.signum() <= 0) {
            throw new CheckedException("退款金额必须大于0");
        }
        boolean wechat = "weixin".equals(order.getPayType());
        int targetStatus = STATUS_REFUNDED;
        if (wechat) {
            String status = wechatPayService.refund(order, amount, refund.getRefundNo(), "售后退款");
            if ("ABNORMAL".equals(status) || "CLOSED".equals(status)) {
                throw new CheckedException("微信退款失败：" + status);
            }
            if (!"SUCCESS".equals(status)) {
                targetStatus = STATUS_REFUNDING;
            }
        }
        LambdaUpdateWrapper<MallOrderRefund> luw = Wrappers.lambdaUpdate();
        luw.set(MallOrderRefund::getStatus, targetStatus);
        luw.set(MallOrderRefund::getAuditTime, LocalDateTime.now());
        luw.set(MallOrderRefund::getAdminRemark, remark == null ? refund.getAdminRemark() : remark);
        if (wechat) {
            luw.set(MallOrderRefund::getPlatformRefundNo, refund.getRefundNo());
        }
        if (targetStatus == STATUS_REFUNDED) {
            luw.set(MallOrderRefund::getRefundTime, LocalDateTime.now());
        }
        luw.eq(MallOrderRefund::getId, id);
        luw.in(MallOrderRefund::getStatus, STATUS_PENDING, STATUS_WAIT_RETURN, STATUS_WAIT_RECEIVE,
                STATUS_REFUNDING);
        if (!super.update(luw)) {
            throw new CheckedException("售后单状态已变化，请刷新后重试");
        }
        rollbackStock(refund.getId());
        if (!wechat) {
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
            bill.setType("pay_product_refund");
            bill.setTitle("商品退款");
            bill.setPrice(amount);
            bill.setBalance(user.getNowMoney());
            bill.setMark("售后退款到余额" + amount + "元（售后单：" + refund.getRefundNo() + "）");
            userBillMapper.insert(bill);
        }
        orderLog(order.getId(), "refund_price", wechat
                ? "微信售后退款" + amount.toPlainString() + "元（售后单：" + refund.getRefundNo()
                        + "，状态：" + targetStatus + "）"
                : "售后退款给用户" + amount.toPlainString() + "元（售后单：" + refund.getRefundNo() + "）");
        if (targetStatus == STATUS_REFUNDED) {
            finalizeOrderAfterRefund(order);
        } else {
            orderMapper.update(null, Wrappers.<MallOrder>lambdaUpdate()
                    .set(MallOrder::getRefundStatus, 3)
                    .eq(MallOrder::getId, order.getId()));
        }
        subscribeService.sendOrderRefund(order, amount,
                targetStatus == STATUS_REFUNDED ? "已退款" : "退款处理中");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleWechatRefundNotify(String refundNo, String refundStatus) {
        if (!StringUtils.hasText(refundNo)) {
            return;
        }
        MallOrderRefund refund = super.getOne(Wrappers.<MallOrderRefund>lambdaQuery()
                .and(w -> w.eq(MallOrderRefund::getRefundNo, refundNo)
                        .or().eq(MallOrderRefund::getPlatformRefundNo, refundNo))
                .last("limit 1"), false);
        if (refund == null) {
            return;
        }
        String status = refundStatus == null ? "" : refundStatus.toUpperCase();
        if ("SUCCESS".equals(status)) {
            if (Integer.valueOf(STATUS_REFUNDED).equals(refund.getStatus())) {
                return;
            }
            if (!super.update(Wrappers.<MallOrderRefund>lambdaUpdate()
                    .set(MallOrderRefund::getStatus, STATUS_REFUNDED)
                    .set(MallOrderRefund::getRefundTime, LocalDateTime.now())
                    .set(MallOrderRefund::getPlatformRefundNo, refundNo)
                    .eq(MallOrderRefund::getId, refund.getId())
                    .in(MallOrderRefund::getStatus, STATUS_REFUNDING, STATUS_WAIT_RECEIVE,
                            STATUS_WAIT_RETURN, STATUS_PENDING))) {
                return;
            }
            MallOrder order = orderMapper.selectById(refund.getOrderId());
            if (order != null) {
                orderLog(order.getId(), "refund_price",
                        "微信退款回调成功（售后单：" + refund.getRefundNo() + "）");
                finalizeOrderAfterRefund(order);
                subscribeService.sendOrderRefund(order, refund.getAmount(), "已退款");
            }
        } else if ("CLOSED".equals(status) || "ABNORMAL".equals(status)) {
            super.update(Wrappers.<MallOrderRefund>lambdaUpdate()
                    .set(MallOrderRefund::getStatus, STATUS_REJECTED)
                    .set(MallOrderRefund::getAdminRemark, "微信退款关闭/异常：" + status)
                    .eq(MallOrderRefund::getId, refund.getId()));
            orderLog(refund.getOrderId(), "refund_notify",
                    "微信退款回调状态：" + status + "（售后单：" + refund.getRefundNo() + "）");
        }
    }

    private void finalizeOrderAfterRefund(MallOrder order) {
        List<MallOrderRefund> refunds = super.list(Wrappers.<MallOrderRefund>lambdaQuery()
                .eq(MallOrderRefund::getOrderId, order.getId())
                .in(MallOrderRefund::getStatus, STATUS_PENDING, STATUS_WAIT_RETURN,
                        STATUS_WAIT_RECEIVE, STATUS_REFUNDING, STATUS_REFUNDED));
        Map<Long, Integer> totalQty = new LinkedHashMap<>();
        BigDecimal totalRefundAmount = BigDecimal.ZERO;
        for (MallOrderRefund refund : refunds) {
            if (Integer.valueOf(STATUS_REFUNDED).equals(refund.getStatus())) {
                totalRefundAmount = totalRefundAmount.add(
                        refund.getAmount() == null ? BigDecimal.ZERO : refund.getAmount());
            }
            List<MallOrderRefundItem> items = refundItemMapper.selectList(
                    Wrappers.<MallOrderRefundItem>lambdaQuery()
                            .eq(MallOrderRefundItem::getRefundId, refund.getId()));
            for (MallOrderRefundItem item : items) {
                totalQty.merge(item.getOrderInfoId(),
                        item.getNum() == null ? 0 : item.getNum(), Integer::sum);
            }
        }
        List<MallOrderInfo> orderInfos = orderInfoMapper.selectList(
                Wrappers.<MallOrderInfo>lambdaQuery().eq(MallOrderInfo::getOrderId, order.getId()));
        boolean allRefunded = !orderInfos.isEmpty();
        for (MallOrderInfo info : orderInfos) {
            int need = info.getPayNum() == null ? 0 : info.getPayNum();
            if (totalQty.getOrDefault(info.getId(), 0) < need) {
                allRefunded = false;
                break;
            }
        }
        if (allRefunded) {
            orderMapper.update(null, Wrappers.<MallOrder>lambdaUpdate()
                    .set(MallOrder::getRefundStatus, 2)
                    .set(MallOrder::getRefundPrice, totalRefundAmount)
                    .eq(MallOrder::getId, order.getId()));
            // 整单全部退完时回滚优惠券 / 活动库存 / 积分 / 成长值 / 佣金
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
            brokerageService.invalidateByOrder(order.getOrderNo());
        } else {
            orderMapper.update(null, Wrappers.<MallOrder>lambdaUpdate()
                    .set(MallOrder::getRefundStatus, 0)
                    .set(MallOrder::getRefundPrice, totalRefundAmount)
                    .eq(MallOrder::getId, order.getId()));
        }
    }

    private void resetOrderRefundStatus(Long orderId) {
        MallOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            return;
        }
        long active = super.count(Wrappers.<MallOrderRefund>lambdaQuery()
                .eq(MallOrderRefund::getOrderId, orderId)
                .in(MallOrderRefund::getStatus, STATUS_PENDING, STATUS_WAIT_RETURN,
                        STATUS_WAIT_RECEIVE, STATUS_REFUNDING));
        if (active == 0) {
            orderMapper.update(null, Wrappers.<MallOrder>lambdaUpdate()
                    .set(MallOrder::getRefundStatus, 0)
                    .set(MallOrder::getRefundApplyAmount, BigDecimal.ZERO)
                    .eq(MallOrder::getId, orderId));
        }
    }

    private Map<Long, Integer> loadRefundedQty(Long orderId) {
        List<MallOrderRefund> refunds = super.list(Wrappers.<MallOrderRefund>lambdaQuery()
                .eq(MallOrderRefund::getOrderId, orderId)
                .in(MallOrderRefund::getStatus, STATUS_PENDING, STATUS_WAIT_RETURN,
                        STATUS_WAIT_RECEIVE, STATUS_REFUNDING, STATUS_REFUNDED));
        Map<Long, Integer> map = new LinkedHashMap<>();
        for (MallOrderRefund refund : refunds) {
            List<MallOrderRefundItem> items = refundItemMapper.selectList(
                    Wrappers.<MallOrderRefundItem>lambdaQuery()
                            .eq(MallOrderRefundItem::getRefundId, refund.getId()));
            for (MallOrderRefundItem item : items) {
                map.merge(item.getOrderInfoId(), item.getNum() == null ? 0 : item.getNum(), Integer::sum);
            }
        }
        return map;
    }

    private BigDecimal loadRefundedAmount(Long orderId) {
        List<MallOrderRefund> refunds = super.list(Wrappers.<MallOrderRefund>lambdaQuery()
                .eq(MallOrderRefund::getOrderId, orderId)
                .in(MallOrderRefund::getStatus, STATUS_REFUNDING, STATUS_REFUNDED));
        BigDecimal sum = BigDecimal.ZERO;
        for (MallOrderRefund refund : refunds) {
            if (refund.getAmount() != null) {
                sum = sum.add(refund.getAmount());
            }
        }
        return sum;
    }

    private void rollbackStock(Long refundId) {
        List<MallOrderRefundItem> items = refundItemMapper.selectList(
                Wrappers.<MallOrderRefundItem>lambdaQuery()
                        .eq(MallOrderRefundItem::getRefundId, refundId));
        for (MallOrderRefundItem item : items) {
            int num = item.getNum() == null ? 0 : item.getNum();
            if (num <= 0) {
                continue;
            }
            LambdaUpdateWrapper<MallProductAttrValue> skuUpdate = Wrappers.lambdaUpdate();
            skuUpdate.setSql("stock = stock + " + num);
            skuUpdate.setSql("version = version + 1");
            skuUpdate.eq(MallProductAttrValue::getId, item.getSkuId());
            if (attrValueMapper.update(null, skuUpdate) == 0) {
                throw new CheckedException("商品库存回滚失败");
            }
            LambdaUpdateWrapper<MallProduct> productUpdate = Wrappers.lambdaUpdate();
            productUpdate.setSql("stock = stock + " + num);
            productUpdate.setSql("version = version + 1");
            productUpdate.eq(MallProduct::getId, item.getProductId());
            if (productMapper.update(null, productUpdate) == 0) {
                throw new CheckedException("商品库存回滚失败");
            }
        }
    }

    private OrderRefundItem toRefundItem(MallOrderInfo info, int num, BigDecimal amount) {
        OrderRefundItem item = new OrderRefundItem();
        item.setOrderInfoId(info.getId());
        item.setProductId(info.getProductId());
        item.setSkuId(info.getSkuId());
        item.setProductName(info.getProductName());
        item.setImage(info.getImage());
        item.setSku(info.getSku());
        item.setPrice(info.getPrice());
        item.setNum(num);
        item.setAmount(amount);
        return item;
    }

    private OrderRefundVo toVo(MallOrderRefund refund) {
        OrderRefundVo vo = new OrderRefundVo();
        vo.setId(refund.getId());
        vo.setRefundNo(refund.getRefundNo());
        vo.setOrderId(refund.getOrderId());
        vo.setOrderNo(refund.getOrderNo());
        vo.setUserId(refund.getUserId());
        vo.setRefundType(refund.getRefundType());
        vo.setStatus(refund.getStatus());
        vo.setStatusText(statusText(refund.getStatus()));
        vo.setAmount(refund.getAmount());
        vo.setReason(refund.getReason());
        vo.setExplainText(refund.getExplainText());
        vo.setImages(refund.getImages());
        vo.setReturnDeliveryName(refund.getReturnDeliveryName());
        vo.setReturnDeliveryId(refund.getReturnDeliveryId());
        vo.setReturnDeliveryTime(refund.getReturnDeliveryTime());
        vo.setAdminRemark(refund.getAdminRemark());
        vo.setPayType(refund.getPayType());
        vo.setPlatformRefundNo(refund.getPlatformRefundNo());
        vo.setAuditTime(refund.getAuditTime());
        vo.setRefundTime(refund.getRefundTime());
        vo.setCreateTime(refund.getCreateTime());
        List<MallOrderRefundItem> items = refundItemMapper.selectList(
                Wrappers.<MallOrderRefundItem>lambdaQuery()
                        .eq(MallOrderRefundItem::getRefundId, refund.getId()));
        List<OrderRefundItem> voItems = new ArrayList<>();
        for (MallOrderRefundItem item : items) {
            OrderRefundItem voItem = new OrderRefundItem();
            voItem.setOrderInfoId(item.getOrderInfoId());
            voItem.setProductId(item.getProductId());
            voItem.setSkuId(item.getSkuId());
            voItem.setProductName(item.getProductName());
            voItem.setImage(item.getImage());
            voItem.setSku(item.getSku());
            voItem.setPrice(item.getPrice());
            voItem.setNum(item.getNum());
            voItem.setAmount(item.getAmount());
            voItems.add(voItem);
        }
        vo.setItems(voItems);
        return vo;
    }

    private String statusText(Integer status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case STATUS_PENDING -> "待审核";
            case STATUS_WAIT_RETURN -> "待退货";
            case STATUS_WAIT_RECEIVE -> "待收货";
            case STATUS_REFUNDING -> "退款中";
            case STATUS_REFUNDED -> "已退款";
            case STATUS_REJECTED -> "已拒绝";
            case STATUS_CLOSED -> "已关闭";
            default -> "";
        };
    }

    private MallOrder requireUserOrder(Long userId, String orderNo) {
        MallOrder order = orderMapper.selectOne(Wrappers.<MallOrder>lambdaQuery()
                .eq(MallOrder::getOrderNo, orderNo)
                .eq(MallOrder::getUserId, userId)
                .eq(MallOrder::getIsDel, false)
                .eq(MallOrder::getIsSystemDel, false)
                .last("limit 1"), false);
        if (order == null) {
            throw new CheckedException("订单不存在");
        }
        return order;
    }

    private MallOrderRefund requireRefund(Long id) {
        MallOrderRefund refund = super.getById(id);
        if (refund == null) {
            throw new CheckedException("售后单不存在");
        }
        return refund;
    }

    private String generateRefundNo() {
        return "RF" + LocalDateTime.now().format(NO_FORMATTER)
                + String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
    }

    private void orderLog(Long orderId, String type, String message) {
        MallOrderStatus status = new MallOrderStatus();
        status.setOrderId(orderId);
        status.setChangeType(type);
        status.setChangeMessage(message);
        orderStatusMapper.insert(status);
    }
}
