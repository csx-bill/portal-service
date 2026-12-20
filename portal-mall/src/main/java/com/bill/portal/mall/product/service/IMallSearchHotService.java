package com.bill.portal.mall.product.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.product.entity.MallSearchHot;
import com.bill.portal.mall.product.req.SearchHotSaveReq;

import java.util.List;

/**
 * 搜索热词 Service
 */
public interface IMallSearchHotService extends IService<MallSearchHot> {

    IPage<MallSearchHot> adminPage(Page<MallSearchHot> page, String keyword, Boolean status);

    List<String> activeKeywords(int limit);

    Long create(SearchHotSaveReq req);

    void update(Long id, SearchHotSaveReq req);

    void delete(Long id);
}
