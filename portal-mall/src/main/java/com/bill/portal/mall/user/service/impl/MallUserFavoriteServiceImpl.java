package com.bill.portal.mall.user.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.mapper.MallProductMapper;
import com.bill.portal.mall.product.vo.AppProductVo;
import com.bill.portal.mall.user.entity.MallUserFavorite;
import com.bill.portal.mall.user.mapper.MallUserFavoriteMapper;
import com.bill.portal.mall.user.service.IMallUserFavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户收藏 Service 实现
 */
@Service
@RequiredArgsConstructor
public class MallUserFavoriteServiceImpl extends ServiceImpl<MallUserFavoriteMapper, MallUserFavorite>
        implements IMallUserFavoriteService {

    private final MallProductMapper productMapper;

    @Override
    public IPage<AppProductVo> page(Long userId, Page<MallUserFavorite> page) {
        IPage<MallUserFavorite> favoritePage = super.page(page, Wrappers.<MallUserFavorite>lambdaQuery()
                .eq(MallUserFavorite::getUserId, userId)
                .orderByDesc(MallUserFavorite::getCreateTime)
                .orderByDesc(MallUserFavorite::getId));
        List<MallUserFavorite> favorites = favoritePage.getRecords();
        List<AppProductVo> records = new ArrayList<>();
        if (!favorites.isEmpty()) {
            List<Long> ids = favorites.stream().map(MallUserFavorite::getProductId).toList();
            List<MallProduct> products = productMapper.selectBatchIds(ids);
            Map<Long, MallProduct> productMap = new HashMap<>();
            for (MallProduct product : products) {
                productMap.put(product.getId(), product);
            }
            for (Long id : ids) {
                MallProduct product = productMap.get(id);
                if (product == null) {
                    continue;
                }
                AppProductVo vo = new AppProductVo();
                vo.setId(product.getId());
                vo.setImage(product.getImage());
                vo.setStoreName(product.getStoreName());
                vo.setPrice(product.getPrice());
                vo.setOtPrice(product.getOtPrice());
                vo.setSales(product.getSales());
                vo.setStock(product.getStock());
                vo.setUnitName(product.getUnitName());
                records.add(vo);
            }
        }
        Page<AppProductVo> result = new Page<>(favoritePage.getCurrent(), favoritePage.getSize(),
                favoritePage.getTotal());
        result.setRecords(records);
        return result;
    }

    @Override
    public boolean isFavorite(Long userId, Long productId) {
        return super.count(Wrappers.<MallUserFavorite>lambdaQuery()
                .eq(MallUserFavorite::getUserId, userId)
                .eq(MallUserFavorite::getProductId, productId)) > 0;
    }

    @Override
    public void add(Long userId, Long productId) {
        MallProduct product = productMapper.selectById(productId);
        if (product == null || !Boolean.TRUE.equals(product.getIsShow())) {
            throw new CheckedException("商品不存在或已下架");
        }
        if (isFavorite(userId, productId)) {
            return;
        }
        MallUserFavorite favorite = new MallUserFavorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        try {
            super.save(favorite);
        } catch (DuplicateKeyException ignored) {
            // 并发重复收藏，视为已收藏
        }
    }

    @Override
    public void remove(Long userId, Long productId) {
        baseMapper.deletePhysical(userId, productId);
    }

    @Override
    public long countByUser(Long userId) {
        return super.count(Wrappers.<MallUserFavorite>lambdaQuery()
                .eq(MallUserFavorite::getUserId, userId));
    }
}
