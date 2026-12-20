package com.bill.portal.mall.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.product.vo.AppProductVo;
import com.bill.portal.mall.user.entity.MallUserFavorite;

/**
 * 用户收藏 Service（C 端买家私人数据）
 */
public interface IMallUserFavoriteService extends IService<MallUserFavorite> {

    IPage<AppProductVo> page(Long userId, Page<MallUserFavorite> page);

    boolean isFavorite(Long userId, Long productId);

    void add(Long userId, Long productId);

    void remove(Long userId, Long productId);

    long countByUser(Long userId);
}
