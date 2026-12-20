package com.bill.portal.mall.marketing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.marketing.entity.MallCoupon;
import com.bill.portal.mall.marketing.mapper.MallCouponMapper;
import com.bill.portal.mall.marketing.req.CouponPageQuery;
import com.bill.portal.mall.marketing.req.CouponSaveReq;
import com.bill.portal.mall.marketing.service.IMallCouponService;
import com.bill.portal.mall.marketing.vo.CouponInfoVo;
import com.bill.portal.mall.marketing.vo.CouponProductVo;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.service.IMallProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 优惠券 Service 实现
 * <p>
 * 编辑即「复制新增」，没有原地修改接口；领取记录（mall_coupon_user）随商城用户模块一起补。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallCouponServiceImpl extends ServiceImpl<MallCouponMapper, MallCoupon>
        implements IMallCouponService {

    private final IMallProductService productService;

    @Override
    public IPage<MallCoupon> page(Page<MallCoupon> page, CouponPageQuery query) {
        LambdaQueryWrapper<MallCoupon> lqw = Wrappers.lambdaQuery();
        if (query.getStatus() != null) {
            lqw.eq(MallCoupon::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getName())) {
            lqw.like(MallCoupon::getName, query.getName());
        }
        lqw.orderByDesc(MallCoupon::getSort).orderByDesc(MallCoupon::getId);
        return super.page(page, lqw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CouponSaveReq req) {
        if (req.getUseType() == null) {
            throw new CheckedException("请选择优惠券使用类型");
        }
        MallCoupon coupon = new MallCoupon();
        coupon.setName(req.getName());
        coupon.setMoney(req.getMoney());
        coupon.setIsLimited(req.getIsLimited());
        coupon.setTotal(req.getTotal());
        coupon.setUseType(req.getUseType());
        coupon.setPrimaryKey(req.getPrimaryKey());
        coupon.setMinPrice(req.getMinPrice());
        coupon.setReceiveStartTime(req.getReceiveStartTime());
        coupon.setReceiveEndTime(req.getReceiveEndTime());
        coupon.setIsFixedTime(req.getIsFixedTime());
        coupon.setUseStartTime(req.getUseStartTime());
        coupon.setUseEndTime(req.getUseEndTime());
        coupon.setDay(req.getDay());
        coupon.setType(req.getType());
        coupon.setSort(req.getSort());
        coupon.setStatus(req.getStatus());

        if (Boolean.TRUE.equals(coupon.getIsLimited())
                && (coupon.getTotal() == null || coupon.getTotal() == 0)) {
            throw new CheckedException("请输入数量！");
        }

        if (coupon.getUseType() > 1 && !StringUtils.hasText(coupon.getPrimaryKey())) {
            throw new CheckedException("请选择商品/分类！");
        }

        coupon.setLastTotal(coupon.getTotal());
        if (!Boolean.TRUE.equals(req.getIsForever())) {
            // 不限时领取：开始时间取当前，结束时间为空即永久可领
            coupon.setReceiveStartTime(LocalDateTime.now());
            coupon.setReceiveEndTime(null);
        } else {
            if (coupon.getReceiveStartTime() == null || coupon.getReceiveEndTime() == null) {
                throw new CheckedException("请选择领取时间范围！");
            }
            if (!coupon.getReceiveStartTime().isBefore(coupon.getReceiveEndTime())) {
                throw new CheckedException("请选择正确的领取时间范围！");
            }
        }

        // 非固定使用时间：按领取后 N 天算，清掉固定时间段
        if (!Boolean.TRUE.equals(req.getIsFixedTime())) {
            if (coupon.getDay() == null || coupon.getDay() == 0) {
                throw new CheckedException("请输入天数！");
            }
            coupon.setUseStartTime(null);
            coupon.setUseEndTime(null);
        }
        super.save(coupon);
        return coupon.getId();
    }

    @Override
    public CouponInfoVo info(Long id) {
        MallCoupon coupon = super.getById(id);
        // 与参考一致：已关闭的券视为失效（详情只服务于「复制新增」，复制按钮只对开启中的券出现）
        if (coupon == null || !Boolean.TRUE.equals(coupon.getStatus())) {
            // 逻辑删除后查询为空，统一按不存在提示
            throw new CheckedException("优惠券信息不存在或者已失效！");
        }
        CouponInfoVo vo = new CouponInfoVo();
        vo.setId(coupon.getId());
        vo.setName(coupon.getName());
        vo.setMoney(coupon.getMoney());
        vo.setIsLimited(coupon.getIsLimited());
        vo.setTotal(coupon.getTotal());
        vo.setLastTotal(coupon.getLastTotal());
        vo.setUseType(coupon.getUseType());
        vo.setPrimaryKey(coupon.getPrimaryKey());
        vo.setMinPrice(coupon.getMinPrice());
        vo.setReceiveStartTime(coupon.getReceiveStartTime());
        vo.setReceiveEndTime(coupon.getReceiveEndTime());
        vo.setIsForever(coupon.getReceiveEndTime() != null);
        vo.setIsFixedTime(coupon.getIsFixedTime());
        vo.setUseStartTime(coupon.getUseStartTime());
        vo.setUseEndTime(coupon.getUseEndTime());
        vo.setDay(coupon.getDay());
        vo.setType(coupon.getType());
        vo.setSort(coupon.getSort());
        vo.setStatus(coupon.getStatus());

        if (StringUtils.hasText(coupon.getPrimaryKey()) && coupon.getUseType() != null
                && coupon.getUseType() == 2) {
            List<Long> productIds = parseIds(coupon.getPrimaryKey());
            vo.setProductList(productService.listByIds(productIds).stream()
                    .map(this::toProductCard)
                    .collect(Collectors.toList()));
        } else {
            vo.setProductList(Collections.emptyList());
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Boolean status) {
        MallCoupon coupon = super.getById(id);
        if (coupon == null) {
            throw new CheckedException("优惠券不存在");
        }
        if (coupon.getStatus().equals(status)) {
            throw new CheckedException("优惠券状态无需变更");
        }
        MallCoupon update = new MallCoupon();
        update.setId(id);
        update.setStatus(status);
        super.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        MallCoupon coupon = super.getById(id);
        if (coupon == null) {
            throw new CheckedException("优惠券不存在");
        }
        super.removeById(id);
    }

    private CouponProductVo toProductCard(MallProduct product) {
        CouponProductVo card = new CouponProductVo();
        card.setId(product.getId());
        card.setImage(product.getImage());
        card.setStoreName(product.getStoreName());
        return card;
    }

    private List<Long> parseIds(String primaryKey) {
        try {
            return Arrays.stream(StringUtils.commaDelimitedListToStringArray(primaryKey))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .map(Long::valueOf)
                    .collect(Collectors.toList());
        } catch (NumberFormatException e) {
            throw new CheckedException("优惠券适用范围数据异常");
        }
    }
}
