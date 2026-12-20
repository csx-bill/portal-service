package com.bill.portal.mall.content.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.content.entity.MallArticle;
import com.bill.portal.mall.content.req.ArticleSaveReq;
import com.bill.portal.mall.content.vo.AppArticleVo;

/**
 * 文章资讯 Service
 */
public interface IMallArticleService extends IService<MallArticle> {

    IPage<MallArticle> adminPage(Page<MallArticle> page, String title, Boolean status);

    IPage<AppArticleVo> appPage(Page<MallArticle> page, String keywords, String sort, String order);

    MallArticle appDetail(Long id);

    Long create(ArticleSaveReq req);

    void update(Long id, ArticleSaveReq req);

    void delete(Long id);
}
