package com.bill.portal.mall.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.product.entity.MallSearchHot;
import com.bill.portal.mall.product.mapper.MallSearchHotMapper;
import com.bill.portal.mall.product.req.SearchHotSaveReq;
import com.bill.portal.mall.product.service.IMallSearchHotService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 搜索热词 Service 实现
 */
@Service
public class MallSearchHotServiceImpl extends ServiceImpl<MallSearchHotMapper, MallSearchHot>
        implements IMallSearchHotService {

    @Override
    public IPage<MallSearchHot> adminPage(Page<MallSearchHot> page, String keyword, Boolean status) {
        LambdaQueryWrapper<MallSearchHot> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.hasText(keyword), MallSearchHot::getKeyword, keyword);
        lqw.eq(status != null, MallSearchHot::getStatus, status);
        lqw.orderByDesc(MallSearchHot::getSort).orderByDesc(MallSearchHot::getId);
        return super.page(page, lqw);
    }

    @Override
    public List<String> activeKeywords(int limit) {
        int size = Math.max(1, Math.min(limit, 20));
        List<MallSearchHot> list = super.list(Wrappers.<MallSearchHot>lambdaQuery()
                .eq(MallSearchHot::getStatus, true)
                .orderByDesc(MallSearchHot::getSort)
                .orderByDesc(MallSearchHot::getId)
                .last("limit " + size));
        List<String> result = new ArrayList<>();
        for (MallSearchHot item : list) {
            if (StringUtils.hasText(item.getKeyword()) && !result.contains(item.getKeyword())) {
                result.add(item.getKeyword());
            }
        }
        return result;
    }

    @Override
    public Long create(SearchHotSaveReq req) {
        String keyword = req.getKeyword().trim();
        long dup = super.count(Wrappers.<MallSearchHot>lambdaQuery()
                .eq(MallSearchHot::getKeyword, keyword));
        if (dup > 0) {
            throw new CheckedException("该搜索词已存在");
        }
        MallSearchHot entity = new MallSearchHot();
        entity.setKeyword(keyword);
        entity.setSort(req.getSort() == null ? 0 : req.getSort());
        entity.setStatus(req.getStatus() == null || Boolean.TRUE.equals(req.getStatus()));
        super.save(entity);
        return entity.getId();
    }

    @Override
    public void update(Long id, SearchHotSaveReq req) {
        MallSearchHot entity = super.getById(id);
        if (entity == null) {
            throw new CheckedException("搜索词不存在");
        }
        String keyword = req.getKeyword().trim();
        long dup = super.count(Wrappers.<MallSearchHot>lambdaQuery()
                .eq(MallSearchHot::getKeyword, keyword)
                .ne(MallSearchHot::getId, id));
        if (dup > 0) {
            throw new CheckedException("该搜索词已存在");
        }
        entity.setKeyword(keyword);
        entity.setSort(req.getSort() == null ? 0 : req.getSort());
        entity.setStatus(req.getStatus() == null || Boolean.TRUE.equals(req.getStatus()));
        super.updateById(entity);
    }

    @Override
    public void delete(Long id) {
        if (super.getById(id) == null) {
            throw new CheckedException("搜索词不存在");
        }
        super.removeById(id);
    }
}
