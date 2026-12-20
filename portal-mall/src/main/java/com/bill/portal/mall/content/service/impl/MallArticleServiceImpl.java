package com.bill.portal.mall.content.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.content.entity.MallArticle;
import com.bill.portal.mall.content.mapper.MallArticleMapper;
import com.bill.portal.mall.content.req.ArticleSaveReq;
import com.bill.portal.mall.content.service.IMallArticleService;
import com.bill.portal.mall.content.vo.AppArticleVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 文章资讯 Service 实现
 */
@Service
@RequiredArgsConstructor
public class MallArticleServiceImpl extends ServiceImpl<MallArticleMapper, MallArticle>
        implements IMallArticleService {

    @Override
    public IPage<MallArticle> adminPage(Page<MallArticle> page, String title, Boolean status) {
        LambdaQueryWrapper<MallArticle> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.hasText(title), MallArticle::getTitle, title);
        lqw.eq(status != null, MallArticle::getStatus, status);
        lqw.orderByDesc(MallArticle::getSort).orderByDesc(MallArticle::getId);
        return super.page(page, lqw);
    }

    @Override
    public IPage<AppArticleVo> appPage(Page<MallArticle> page, String keywords,
                                       String sort, String order) {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<MallArticle> lqw = Wrappers.lambdaQuery();
        lqw.select(MallArticle::getId, MallArticle::getTitle, MallArticle::getAuthor,
                MallArticle::getCover, MallArticle::getSummary, MallArticle::getPublishTime,
                MallArticle::getCreateTime, MallArticle::getSort, MallArticle::getViews);
        lqw.eq(MallArticle::getStatus, true);
        lqw.and(w -> w.isNull(MallArticle::getPublishTime).or().le(MallArticle::getPublishTime, now));
        lqw.like(StringUtils.hasText(keywords), MallArticle::getTitle, keywords);
        boolean asc = "asc".equalsIgnoreCase(order);
        if ("views".equalsIgnoreCase(sort)) {
            lqw.orderBy(true, asc, MallArticle::getViews);
        } else if ("publish".equalsIgnoreCase(sort)) {
            lqw.orderBy(true, asc, MallArticle::getPublishTime);
        } else {
            lqw.orderByDesc(MallArticle::getSort)
                    .orderByDesc(MallArticle::getPublishTime);
        }
        lqw.orderByDesc(MallArticle::getId);
        IPage<MallArticle> result = super.page(page, lqw);
        Page<AppArticleVo> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<AppArticleVo> records = new ArrayList<>();
        for (MallArticle article : result.getRecords()) {
            AppArticleVo vo = new AppArticleVo();
            vo.setId(article.getId());
            vo.setTitle(article.getTitle());
            vo.setAuthor(article.getAuthor());
            vo.setCover(article.getCover());
            vo.setSummary(article.getSummary());
            vo.setViews(article.getViews() == null ? 0 : article.getViews());
            vo.setPublishTime(article.getPublishTime() == null
                    ? article.getCreateTime() : article.getPublishTime());
            vo.setCreateTime(article.getCreateTime());
            records.add(vo);
        }
        voPage.setRecords(records);
        return voPage;
    }

    @Override
    public MallArticle appDetail(Long id) {
        MallArticle article = id == null ? null : super.getById(id);
        if (article == null || !Boolean.TRUE.equals(article.getStatus())) {
            throw new CheckedException("文章不存在或已下线");
        }
        if (article.getPublishTime() != null && article.getPublishTime().isAfter(LocalDateTime.now())) {
            throw new CheckedException("文章尚未发布");
        }
        LambdaUpdateWrapper<MallArticle> luw = Wrappers.lambdaUpdate();
        luw.setSql("views = IFNULL(views, 0) + 1").eq(MallArticle::getId, article.getId());
        super.update(luw);
        article.setViews((article.getViews() == null ? 0 : article.getViews()) + 1);
        return article;
    }

    @Override
    public Long create(ArticleSaveReq req) {
        MallArticle article = new MallArticle();
        apply(article, req);
        super.save(article);
        return article.getId();
    }

    @Override
    public void update(Long id, ArticleSaveReq req) {
        MallArticle article = super.getById(id);
        if (article == null) {
            throw new CheckedException("文章不存在");
        }
        apply(article, req);
        super.updateById(article);
    }

    @Override
    public void delete(Long id) {
        MallArticle article = super.getById(id);
        if (article == null) {
            throw new CheckedException("文章不存在");
        }
        super.removeById(id);
    }

    private void apply(MallArticle article, ArticleSaveReq req) {
        article.setTitle(req.getTitle().trim());
        article.setAuthor(req.getAuthor() == null ? "" : req.getAuthor().trim());
        article.setCover(req.getCover() == null ? "" : req.getCover().trim());
        article.setSummary(req.getSummary() == null ? "" : req.getSummary().trim());
        article.setContent(req.getContent() == null ? "" : req.getContent());
        article.setStatus(req.getStatus() == null || Boolean.TRUE.equals(req.getStatus()));
        article.setSort(req.getSort() == null ? 0 : req.getSort());
        article.setPublishTime(req.getPublishTime());
    }
}
