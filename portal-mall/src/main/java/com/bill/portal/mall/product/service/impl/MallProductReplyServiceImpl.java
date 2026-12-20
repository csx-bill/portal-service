package com.bill.portal.mall.product.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.order.entity.MallOrder;
import com.bill.portal.mall.order.entity.MallOrderInfo;
import com.bill.portal.mall.order.mapper.MallOrderInfoMapper;
import com.bill.portal.mall.order.mapper.MallOrderMapper;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.entity.MallProductReply;
import com.bill.portal.mall.product.mapper.MallProductMapper;
import com.bill.portal.mall.product.mapper.MallProductReplyMapper;
import com.bill.portal.mall.product.req.AppProductReplySubmitReq;
import com.bill.portal.mall.product.req.ProductReplyCommentReq;
import com.bill.portal.mall.product.req.ProductReplyPageQuery;
import com.bill.portal.mall.product.req.ProductReplyReq;
import com.bill.portal.mall.product.service.IMallProductReplyService;
import com.bill.portal.mall.product.vo.AppProductReplySummaryVo;
import com.bill.portal.mall.product.vo.AppProductReplyVo;
import com.bill.portal.mall.product.vo.ProductReplyVo;
import com.bill.portal.mall.product.vo.ReplyProductVo;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 商品评论 Service 实现
 * <p>
 * 评论列表用 exists 关联商品表：只统计未删除商品的评论
 */
@Service
@RequiredArgsConstructor
public class MallProductReplyServiceImpl extends ServiceImpl<MallProductReplyMapper, MallProductReply>
        implements IMallProductReplyService {

    private static final DateTimeFormatter CREATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final MallProductMapper productMapper;
    private final MallOrderMapper orderMapper;
    private final MallOrderInfoMapper orderInfoMapper;
    private final MallUserMapper userMapper;

    @Override
    public IPage<ProductReplyVo> page(Page<MallProductReply> page, ProductReplyPageQuery query) {
        String nickname = decodeKeyword(query.getNickname());
        String productSearch = decodeKeyword(query.getProductSearch());

        // 只统计未删除商品的评论；按商品名称搜索时在同一子查询里过滤
        String existsSql = "select 1 from mall_product p where p.id = mall_product_reply.product_id and p.del_flag = 0"
                + (productSearch != null ? " and p.store_name like {0}" : "");
        LambdaQueryWrapper<MallProductReply> lqw = Wrappers.lambdaQuery();
        if (productSearch != null) {
            lqw.exists(existsSql, "%" + productSearch + "%");
        } else {
            lqw.exists(existsSql);
        }
        lqw.like(StringUtils.hasText(nickname), MallProductReply::getNickname, nickname);
        lqw.eq(query.getIsReply() != null, MallProductReply::getIsReply, query.getIsReply());
        LocalDateTime[] range = parseDateLimit(query.getDateLimit());
        if (range != null) {
            lqw.between(MallProductReply::getCreateTime, range[0], range[1]);
        }
        lqw.orderByDesc(MallProductReply::getId);

        IPage<MallProductReply> result = super.page(page, lqw);
        if (CollUtil.isEmpty(result.getRecords())) {
            return emptyPage(page);
        }
        // 批量查商品，避免逐行查询
        Map<Long, ReplyProductVo> productMap = productMapper.selectList(Wrappers.<MallProduct>lambdaQuery()
                        .select(MallProduct::getId, MallProduct::getImage, MallProduct::getStoreName)
                        .in(MallProduct::getId,
                                result.getRecords().stream().map(MallProductReply::getProductId).distinct().toList()))
                .stream()
                .map(product -> BeanUtil.copyProperties(product, ReplyProductVo.class))
                .collect(Collectors.toMap(ReplyProductVo::getId, Function.identity(), (a, b) -> a));
        return result.convert(reply -> {
            ProductReplyVo vo = new ProductReplyVo();
            BeanUtil.copyProperties(reply, vo);
            vo.setStoreProduct(productMap.get(reply.getProductId()));
            return vo;
        });
    }

    @Override
    public AppProductReplySummaryVo appList(Long productId, Integer limit) {
        AppProductReplySummaryVo summary = new AppProductReplySummaryVo();
        if (productId == null) {
            return summary;
        }
        int size = limit == null ? 10 : Math.min(Math.max(limit, 1), 20);

        long total = super.count(Wrappers.<MallProductReply>lambdaQuery()
                .eq(MallProductReply::getProductId, productId));
        long good = super.count(Wrappers.<MallProductReply>lambdaQuery()
                .eq(MallProductReply::getProductId, productId)
                .ge(MallProductReply::getProductScore, 4));
        summary.setTotal(total);
        // 好评率按百分比返回，保留一位小数
        summary.setGoodRate(total == 0 ? 0D : Math.round(good * 1000D / total) / 10D);

        Page<MallProductReply> page = new Page<>(1, size, false);
        List<MallProductReply> records = super.page(page, Wrappers.<MallProductReply>lambdaQuery()
                        .eq(MallProductReply::getProductId, productId)
                        .orderByDesc(MallProductReply::getId))
                .getRecords();
        List<AppProductReplyVo> list = new ArrayList<>();
        for (MallProductReply reply : records) {
            AppProductReplyVo vo = new AppProductReplyVo();
            BeanUtil.copyProperties(reply, vo);
            list.add(vo);
        }
        summary.setList(list);
        return summary;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void virtualCreate(ProductReplyReq req) {
        MallProductReply reply = new MallProductReply();
        BeanUtil.copyProperties(req, reply);
        reply.setId(null);
        reply.setIsReply(false);
        reply.setPics(req.getPics() == null ? new ArrayList<>() : req.getPics());
        super.save(reply);
        // 审计字段在插入时由框架强制填充为当前时间，虚拟评论指定的评论时间在插入后回写
        LocalDateTime createTime = LocalDateTime.now();
        if (StringUtils.hasText(req.getCreateTime())) {
            try {
                createTime = LocalDateTime.parse(req.getCreateTime().trim(), CREATE_TIME_FORMAT);
            } catch (Exception e) {
                throw new CheckedException("评论时间格式错误，应为 yyyy-MM-dd HH:mm:ss");
            }
        }
        super.update(Wrappers.<MallProductReply>lambdaUpdate()
                .set(MallProductReply::getCreateTime, createTime)
                .eq(MallProductReply::getId, reply.getId()));
    }

    @Override
    public void delete(Long id) {
        if (super.getById(id) == null) {
            throw new CheckedException("评论不存在");
        }
        super.removeById(id);
    }

    @Override
    public void comment(Long id, ProductReplyCommentReq req) {
        if (super.getById(id) == null) {
            throw new CheckedException("评论不存在");
        }
        super.update(Wrappers.<MallProductReply>lambdaUpdate()
                .set(MallProductReply::getMerchantReplyContent, req.getMerchantReplyContent())
                .set(MallProductReply::getMerchantReplyTime, LocalDateTime.now())
                .set(MallProductReply::getIsReply, true)
                .eq(MallProductReply::getId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitByUser(Long userId, AppProductReplySubmitReq req) {
        MallOrder order = orderMapper.selectOne(Wrappers.<MallOrder>lambdaQuery()
                .eq(MallOrder::getOrderNo, req.getOrderNo())
                .eq(MallOrder::getUserId, userId)
                .last("limit 1"), false);
        if (order == null) {
            throw new CheckedException("订单不存在");
        }
        if (!Boolean.TRUE.equals(order.getPaid())) {
            throw new CheckedException("订单未支付，无法评价");
        }
        if (order.getStatus() == null || order.getStatus() < 2) {
            throw new CheckedException("确认收货后才能评价");
        }
        if (order.getRefundStatus() != null && order.getRefundStatus() != 0) {
            throw new CheckedException("退款/售后订单无法评价");
        }
        MallOrderInfo orderItem = orderInfoMapper.selectOne(Wrappers.<MallOrderInfo>lambdaQuery()
                .eq(MallOrderInfo::getOrderId, order.getId())
                .eq(MallOrderInfo::getProductId, req.getProductId())
                .last("limit 1"), false);
        if (orderItem == null) {
            throw new CheckedException("订单中没有该商品");
        }
        long exists = super.count(Wrappers.<MallProductReply>lambdaQuery()
                .eq(MallProductReply::getOrderId, order.getId())
                .eq(MallProductReply::getProductId, req.getProductId()));
        if (exists > 0) {
            throw new CheckedException("该商品已评价");
        }
        MallUser user = userMapper.selectById(userId);
        MallProductReply reply = new MallProductReply();
        reply.setProductId(req.getProductId());
        reply.setOrderId(order.getId());
        reply.setOrderNo(order.getOrderNo());
        reply.setUserId(userId);
        reply.setProductScore(req.getProductScore());
        reply.setServiceScore(req.getServiceScore());
        reply.setComment(req.getComment() == null ? "" : req.getComment().trim());
        reply.setPics(req.getPics() == null ? new ArrayList<>() : req.getPics());
        reply.setIsReply(false);
        reply.setNickname(user == null || !StringUtils.hasText(user.getNickname())
                ? "匿名用户" : user.getNickname());
        reply.setAvatar(user == null || user.getAvatar() == null ? "" : user.getAvatar());
        reply.setSku(orderItem.getSku());
        try {
            super.save(reply);
        } catch (DuplicateKeyException e) {
            throw new CheckedException("该商品已评价");
        }
        // 订单内商品全部评价后，状态推进为已完成
        List<MallOrderInfo> items = orderInfoMapper.selectList(Wrappers.<MallOrderInfo>lambdaQuery()
                .eq(MallOrderInfo::getOrderId, order.getId()));
        Set<Long> productIds = new HashSet<>();
        for (MallOrderInfo item : items) {
            if (item.getProductId() != null) {
                productIds.add(item.getProductId());
            }
        }
        long replied = super.count(Wrappers.<MallProductReply>lambdaQuery()
                .eq(MallProductReply::getOrderId, order.getId()));
        if (!productIds.isEmpty() && replied >= productIds.size()) {
            LambdaUpdateWrapper<MallOrder> update = Wrappers.lambdaUpdate();
            update.set(MallOrder::getStatus, 3);
            update.eq(MallOrder::getId, order.getId());
            update.eq(MallOrder::getStatus, 2);
            orderMapper.update(null, update);
        }
        return reply.getId();
    }

    private IPage<ProductReplyVo> emptyPage(Page<MallProductReply> page) {
        Page<ProductReplyVo> empty = new Page<>(page.getCurrent(), page.getSize());
        empty.setTotal(0);
        empty.setRecords(new ArrayList<>());
        return empty;
    }

    /**
     * 搜索关键字：去空白，为空时返回 null 表示不过滤
     */
    private String decodeKeyword(String keyword) {
        return StringUtils.hasText(keyword) ? URLDecoder.decode(keyword.trim(), StandardCharsets.UTF_8) : null;
    }

    /**
     * 日期区间：
     * 形如 yyyy-MM-dd,yyyy-MM-dd，转成 [起日 00:00:00, 止日 23:59:59]；为空或格式不对时不过滤
     */
    private LocalDateTime[] parseDateLimit(String dateLimit) {
        if (!StringUtils.hasText(dateLimit)) {
            return null;
        }
        List<String> list = Arrays.stream(dateLimit.split(",")).map(String::trim).filter(StringUtils::hasText).toList();
        if (list.size() != 2) {
            throw new CheckedException("选择时间参数格式错误，请选择时间范围（格式：yyyy-MM-dd）");
        }
        LocalDateTime start;
        LocalDateTime end;
        try {
            start = LocalDate.parse(list.get(0)).atStartOfDay();
            end = LocalDate.parse(list.get(1)).atTime(LocalTime.MAX);
        } catch (Exception e) {
            throw new CheckedException("选择时间参数格式错误，请选择时间范围（格式：yyyy-MM-dd）");
        }
        if (start.isAfter(end)) {
            throw new CheckedException("开始时间不能大于结束时间！");
        }
        return new LocalDateTime[]{start, end};
    }
}
