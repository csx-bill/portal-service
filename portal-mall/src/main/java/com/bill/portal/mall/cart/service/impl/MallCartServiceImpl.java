package com.bill.portal.mall.cart.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.cart.entity.MallCart;
import com.bill.portal.mall.cart.mapper.MallCartMapper;
import com.bill.portal.mall.cart.req.CartSaveReq;
import com.bill.portal.mall.cart.service.IMallCartService;
import com.bill.portal.mall.cart.vo.CartVo;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.entity.MallProductAttrValue;
import com.bill.portal.mall.product.service.IMallProductAttrValueService;
import com.bill.portal.mall.product.service.IMallProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 购物车 Service 实现
 * <p>
 * 有效性不落库：商品已上架、SKU 上架且库存>0 视为有效，其余归入失效桶。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallCartServiceImpl extends ServiceImpl<MallCartMapper, MallCart>
        implements IMallCartService {

    private final IMallProductService productService;
    private final IMallProductAttrValueService attrValueService;

    @Override
    public List<CartVo> listByUser(Long userId, Boolean isValid) {
        List<CartVo> all = loadRows(userId, null);
        boolean wantValid = !Boolean.FALSE.equals(isValid);
        return all.stream()
                .filter((vo) -> Boolean.TRUE.equals(vo.getAttrStatus()) == wantValid)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(Long userId, CartSaveReq req) {
        MallProduct product = productService.getById(req.getProductId());
        if (product == null || !Boolean.TRUE.equals(product.getIsShow())) {
            throw new CheckedException("商品已下架");
        }
        MallProductAttrValue sku = attrValueService.getById(req.getSkuId());
        if (sku == null || !sku.getProductId().equals(req.getProductId())) {
            throw new CheckedException("商品规格不存在");
        }
        if (!Boolean.TRUE.equals(sku.getIsShow()) || sku.getStock() == null || sku.getStock() <= 0) {
            throw new CheckedException("该规格暂时缺货");
        }
        MallCart exist = super.getOne(Wrappers.<MallCart>lambdaQuery()
                .eq(MallCart::getUserId, userId)
                .eq(MallCart::getSkuId, req.getSkuId())
                .last("limit 1"), false);
        if (exist != null) {
            int num = exist.getCartNum() + req.getCartNum();
            if (num > 99) {
                throw new CheckedException("购买数量最多为99");
            }
            exist.setCartNum(num);
            super.updateById(exist);
            return exist.getId();
        }
        MallCart row = new MallCart();
        row.setUserId(userId);
        row.setProductId(req.getProductId());
        row.setSkuId(req.getSkuId());
        row.setCartNum(req.getCartNum());
        super.save(row);
        return row.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId, List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        baseMapper.deletePhysically(userId, ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateNum(Long userId, Long id, Integer number) {
        if (number == null || number < 1 || number > 99) {
            throw new CheckedException("购买数量须在 1-99 之间");
        }
        MallCart row = requireOwn(userId, id);
        row.setCartNum(number);
        super.updateById(row);
    }

    @Override
    public int count(Long userId, String type) {
        List<CartVo> valid = listByUser(userId, true);
        if ("sum".equals(type)) {
            return valid.stream().mapToInt(CartVo::getCartNum).sum();
        }
        return valid.size();
    }

    @Override
    public List<MallCart> listOwned(Long userId, List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new CheckedException("请选择要购买的商品");
        }
        List<MallCart> rows = super.list(Wrappers.<MallCart>lambdaQuery()
                .eq(MallCart::getUserId, userId)
                .in(MallCart::getId, ids));
        if (rows.size() != ids.size()) {
            throw new CheckedException("购物车数据有误，请刷新后重试");
        }
        return rows;
    }

    private MallCart requireOwn(Long userId, Long id) {
        MallCart row = super.getById(id);
        if (row == null || !row.getUserId().equals(userId)) {
            throw new CheckedException("购物车数据不存在");
        }
        return row;
    }

    private List<CartVo> loadRows(Long userId, List<Long> ids) {
        List<MallCart> rows = ids == null
                ? super.list(Wrappers.<MallCart>lambdaQuery()
                        .eq(MallCart::getUserId, userId)
                        .orderByDesc(MallCart::getId))
                : super.list(Wrappers.<MallCart>lambdaQuery()
                        .eq(MallCart::getUserId, userId)
                        .in(MallCart::getId, ids));
        if (rows.isEmpty()) {
            return List.of();
        }
        Map<Long, MallProduct> productMap = productService.listByIds(
                        rows.stream().map(MallCart::getProductId).distinct().toList()).stream()
                .collect(Collectors.toMap(MallProduct::getId, Function.identity()));
        Map<Long, MallProductAttrValue> skuMap = attrValueService.listByIds(
                        rows.stream().map(MallCart::getSkuId).distinct().toList()).stream()
                .collect(Collectors.toMap(MallProductAttrValue::getId, Function.identity()));
        return rows.stream().map(row -> {
            CartVo vo = new CartVo();
            vo.setId(row.getId());
            vo.setProductId(row.getProductId());
            vo.setSkuId(row.getSkuId());
            vo.setCartNum(row.getCartNum());
            MallProduct product = productMap.get(row.getProductId());
            MallProductAttrValue sku = skuMap.get(row.getSkuId());
            if (product != null) {
                vo.setProductName(product.getStoreName());
            }
            if (sku != null) {
                vo.setSku(sku.getSuk());
                vo.setPrice(sku.getPrice());
                vo.setStock(sku.getStock());
                vo.setImage(sku.getImage() != null && !sku.getImage().isEmpty()
                        ? sku.getImage() : (product == null ? null : product.getImage()));
            } else if (product != null) {
                vo.setImage(product.getImage());
            }
            boolean valid = product != null
                    && Boolean.TRUE.equals(product.getIsShow())
                    && sku != null
                    && Boolean.TRUE.equals(sku.getIsShow())
                    && sku.getStock() != null && sku.getStock() > 0;
            vo.setAttrStatus(valid);
            return vo;
        }).collect(Collectors.toList());
    }
}