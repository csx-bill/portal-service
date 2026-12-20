package com.bill.portal.mall.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.user.entity.MallUserBrowseHistory;
import com.bill.portal.mall.user.vo.BrowseProductVo;

/**
 * 用户浏览记录 Service
 */
public interface IMallUserBrowseHistoryService extends IService<MallUserBrowseHistory> {

    IPage<BrowseProductVo> page(Long userId, Page<MallUserBrowseHistory> page);

    void record(Long userId, Long productId);

    void remove(Long userId, Long productId);

    void clear(Long userId);

    long countByUser(Long userId);
}
