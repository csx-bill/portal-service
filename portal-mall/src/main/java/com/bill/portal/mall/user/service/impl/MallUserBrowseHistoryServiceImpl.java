package com.bill.portal.mall.user.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.mapper.MallProductMapper;
import com.bill.portal.mall.user.entity.MallUserBrowseHistory;
import com.bill.portal.mall.user.mapper.MallUserBrowseHistoryMapper;
import com.bill.portal.mall.user.service.IMallUserBrowseHistoryService;
import com.bill.portal.mall.user.vo.BrowseProductVo;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户浏览记录 Service 实现
 */
@Service
@RequiredArgsConstructor
public class MallUserBrowseHistoryServiceImpl
        extends ServiceImpl<MallUserBrowseHistoryMapper, MallUserBrowseHistory>
        implements IMallUserBrowseHistoryService {

    private final MallProductMapper productMapper;

    @Override
    public IPage<BrowseProductVo> page(Long userId, Page<MallUserBrowseHistory> page) {
        IPage<MallUserBrowseHistory> historyPage = super.page(page,
                Wrappers.<MallUserBrowseHistory>lambdaQuery()
                        .eq(MallUserBrowseHistory::getUserId, userId)
                        .orderByDesc(MallUserBrowseHistory::getViewTime)
                        .orderByDesc(MallUserBrowseHistory::getId));
        List<MallUserBrowseHistory> rows = historyPage.getRecords();
        List<BrowseProductVo> records = new ArrayList<>();
        if (!rows.isEmpty()) {
            List<Long> ids = rows.stream().map(MallUserBrowseHistory::getProductId).toList();
            Map<Long, MallProduct> productMap = new HashMap<>();
            for (MallProduct product : productMapper.selectBatchIds(ids)) {
                productMap.put(product.getId(), product);
            }
            for (MallUserBrowseHistory row : rows) {
                MallProduct product = productMap.get(row.getProductId());
                if (product == null) {
                    continue;
                }
                BrowseProductVo vo = new BrowseProductVo();
                vo.setId(product.getId());
                vo.setImage(product.getImage());
                vo.setStoreName(product.getStoreName());
                vo.setPrice(product.getPrice());
                vo.setOtPrice(product.getOtPrice());
                vo.setSales(product.getSales());
                vo.setStock(product.getStock());
                vo.setUnitName(product.getUnitName());
                vo.setViewTime(row.getViewTime());
                records.add(vo);
            }
        }
        Page<BrowseProductVo> result = new Page<>(historyPage.getCurrent(), historyPage.getSize(),
                historyPage.getTotal());
        result.setRecords(records);
        return result;
    }

    @Override
    public void record(Long userId, Long productId) {
        MallProduct product = productMapper.selectById(productId);
        if (product == null || !Boolean.TRUE.equals(product.getIsShow())) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        MallUserBrowseHistory exists = super.getOne(Wrappers.<MallUserBrowseHistory>lambdaQuery()
                .eq(MallUserBrowseHistory::getUserId, userId)
                .eq(MallUserBrowseHistory::getProductId, productId)
                .last("limit 1"), false);
        if (exists != null) {
            exists.setViewTime(now);
            super.updateById(exists);
            return;
        }
        MallUserBrowseHistory row = new MallUserBrowseHistory();
        row.setUserId(userId);
        row.setProductId(productId);
        row.setViewTime(now);
        try {
            super.save(row);
        } catch (DuplicateKeyException e) {
            super.update(Wrappers.<MallUserBrowseHistory>lambdaUpdate()
                    .set(MallUserBrowseHistory::getViewTime, now)
                    .eq(MallUserBrowseHistory::getUserId, userId)
                    .eq(MallUserBrowseHistory::getProductId, productId));
        }
    }

    @Override
    public void remove(Long userId, Long productId) {
        baseMapper.deletePhysical(userId, productId);
    }

    @Override
    public void clear(Long userId) {
        baseMapper.deleteAllByUser(userId);
    }

    @Override
    public long countByUser(Long userId) {
        return super.count(Wrappers.<MallUserBrowseHistory>lambdaQuery()
                .eq(MallUserBrowseHistory::getUserId, userId));
    }
}
