package com.bill.portal.mall.cart.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.cart.entity.MallCart;
import com.bill.portal.mall.cart.req.CartSaveReq;
import com.bill.portal.mall.cart.vo.CartVo;

import java.util.List;

/**
 * 购物车 Service（用户侧，全部按 uid 校验归属）
 */
public interface IMallCartService extends IService<MallCart> {

    /**
     * 购物车列表（联表商品/SKU，有效性实时计算后按 isValid 分桶）
     */
    List<CartVo> listByUser(Long userId, Boolean isValid);

    /**
     * 加入购物车：同 SKU 合并数量
     */
    Long add(Long userId, CartSaveReq req);

    /**
     * 批量删除（校验归属）
     */
    void delete(Long userId, List<Long> ids);

    /**
     * 修改数量（1-99，校验归属）
     */
    void updateNum(Long userId, Long id, Integer number);

    /**
     * 数量统计：total 行数 / sum 数量合计（仅有效行）
     */
    int count(Long userId, String type);

    /**
     * 列出指定勾选行（下单用；校验归属与勾选非空）
     */
    List<MallCart> listOwned(Long userId, List<Long> ids);
}
