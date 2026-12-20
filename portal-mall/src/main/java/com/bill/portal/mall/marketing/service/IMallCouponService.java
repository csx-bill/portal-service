package com.bill.portal.mall.marketing.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.marketing.entity.MallCoupon;
import com.bill.portal.mall.marketing.req.CouponPageQuery;
import com.bill.portal.mall.marketing.req.CouponSaveReq;
import com.bill.portal.mall.marketing.vo.CouponInfoVo;

/**
 * 优惠券 Service
 * <p>
 * 编辑即「复制新增」：详情接口供复制回填，没有原地修改接口（与参考产品一致）。
 */
public interface IMallCouponService extends IService<MallCoupon> {

    /**
     * 分页列表，排序 sort、id 倒序
     */
    IPage<MallCoupon> page(Page<MallCoupon> page, CouponPageQuery query);

    /**
     * 新增（复制也走这里），返回新券 ID
     */
    Long create(CouponSaveReq req);

    /**
     * 详情，供复制回填；商品券时附带关联的商品卡片
     */
    CouponInfoVo info(Long id);

    /**
     * 开启 / 关闭，状态未变化时拒绝
     */
    void updateStatus(Long id, Boolean status);

    /**
     * 删除（逻辑删除）
     */
    void delete(Long id);
}
