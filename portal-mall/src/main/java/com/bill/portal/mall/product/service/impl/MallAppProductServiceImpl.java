package com.bill.portal.mall.product.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.product.entity.MallCategory;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.req.AppProductPageQuery;
import com.bill.portal.mall.product.req.ProductPageQuery;
import com.bill.portal.mall.product.service.IMallAppProductService;
import com.bill.portal.mall.product.service.IMallCategoryService;
import com.bill.portal.mall.product.service.IMallProductService;
import com.bill.portal.mall.product.vo.AppHomeVo;
import com.bill.portal.mall.product.vo.AppProductDetailVo;
import com.bill.portal.mall.product.vo.AppProductVo;
import com.bill.portal.mall.product.vo.AppSkuVo;
import com.bill.portal.mall.product.vo.CategoryTreeVo;
import com.bill.portal.mall.product.vo.ProductInfoVo;
import com.bill.portal.mall.product.vo.ProductSkuVo;
import com.bill.portal.mall.product.vo.ProductVo;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.entity.MallUserLevel;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import com.bill.portal.mall.user.service.IMallUserLevelService;
import com.bill.portal.mall.user.support.MallUserAuth;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 小程序商品浏览 Service 实现
 */
@Service
@RequiredArgsConstructor
public class MallAppProductServiceImpl implements IMallAppProductService {

    private final IMallProductService productService;
    private final IMallCategoryService categoryService;
    private final MallUserMapper userMapper;
    private final IMallUserLevelService levelService;

    @Override
    public AppHomeVo home() {
        int discount = currentDiscount();
        AppHomeVo vo = new AppHomeVo();
        vo.setCategories(categories());
        vo.setHotProducts(products(Wrappers.<MallProduct>lambdaQuery()
                .eq(MallProduct::getIsShow, true)
                .eq(MallProduct::getIsHot, true)
                .orderByDesc(MallProduct::getSort)
                .orderByDesc(MallProduct::getId)
                .last("limit 6"), discount));
        vo.setNewProducts(products(Wrappers.<MallProduct>lambdaQuery()
                .eq(MallProduct::getIsShow, true)
                .eq(MallProduct::getIsNew, true)
                .orderByDesc(MallProduct::getSort)
                .orderByDesc(MallProduct::getId)
                .last("limit 6"), discount));
        vo.setRecommendProducts(products(Wrappers.<MallProduct>lambdaQuery()
                .eq(MallProduct::getIsShow, true)
                .orderByDesc(MallProduct::getSort)
                .orderByDesc(MallProduct::getId)
                .last("limit 10"), discount));
        return vo;
    }

    @Override
    public IPage<AppProductVo> page(Page<MallProduct> page, AppProductPageQuery query) {
        String cateId = null;
        if (query.getCateId() != null) {
            cateId = resolveCategoryIds(query.getCateId());
            if (cateId == null) {
                Page<AppProductVo> empty = new Page<>(page.getCurrent(), page.getSize(), 0);
                empty.setRecords(new ArrayList<>());
                return empty;
            }
        }
        ProductPageQuery productQuery = new ProductPageQuery();
        productQuery.setType(1);
        productQuery.setCateId(cateId);
        productQuery.setKeywords(query.getKeywords());
        int discount = currentDiscount();
        return productService.page(page, productQuery).convert(item -> toAppProductVo(item, discount));
    }

    @Override
    public AppProductDetailVo detail(Long id) {
        MallProduct product = productService.getById(id);
        if (product == null || !Boolean.TRUE.equals(product.getIsShow())) {
            throw new CheckedException("商品不存在或已下架");
        }
        ProductInfoVo info = productService.info(id);
        int discount = currentDiscount();
        AppProductDetailVo vo = new AppProductDetailVo();
        vo.setId(product.getId());
        vo.setImage(product.getImage());
        vo.setSliderImage(product.getSliderImage());
        vo.setStoreName(product.getStoreName());
        vo.setPrice(product.getPrice());
        vo.setOtPrice(product.getOtPrice());
        vo.setUnitName(product.getUnitName());
        vo.setSales(product.getSales());
        vo.setStock(product.getStock());
        vo.setSpecType(product.getSpecType());
        vo.setMemberDiscount(discount);
        vo.setMemberPrice(memberPrice(product.getPrice(), discount));
        vo.setAttr(info.getAttr());
        vo.setContent(info.getContent());
        vo.setGuaranteeList(info.getGuaranteeList());
        vo.setSkus(info.getAttrValue() == null ? new ArrayList<>()
                : info.getAttrValue().stream()
                .filter(sku -> Boolean.TRUE.equals(sku.getIsShow()))
                .map(sku -> toSkuVo(sku, discount))
                .collect(Collectors.toList()));
        return vo;
    }

    @Override
    public List<CategoryTreeVo> categories() {
        return categoryService.tree(1, null);
    }

    private List<AppProductVo> products(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MallProduct> query,
                                        int discount) {
        return productService.list(query).stream()
                .map(product -> toProductVo(product, discount))
                .collect(Collectors.toList());
    }

    /** 当前商城用户的会员折扣（100 表示无折扣；匿名或异常一律按无折扣） */
    private int currentDiscount() {
        try {
            Long userId = MallUserAuth.currentUserId();
            MallUser user = userMapper.selectById(userId);
            if (user == null) {
                return 100;
            }
            MallUserLevel level = levelService.levelForGrowth(
                    user.getGrowth() == null ? 0 : user.getGrowth());
            if (level == null || level.getDiscount() == null) {
                return 100;
            }
            int discount = level.getDiscount();
            return discount > 0 && discount < 100 ? discount : 100;
        } catch (Exception e) {
            return 100;
        }
    }

    private BigDecimal memberPrice(BigDecimal price, int discount) {
        if (price == null || discount >= 100 || discount <= 0) {
            return null;
        }
        return price.multiply(BigDecimal.valueOf(discount))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    /**
     * 父分类展开：选中分类 + path 中包含该分类的下级分类；分类不存在/禁用返回 null
     */
    private String resolveCategoryIds(Long cateId) {
        MallCategory selected = categoryService.getById(cateId);
        if (selected == null || !Boolean.TRUE.equals(selected.getStatus())) {
            return null;
        }
        List<MallCategory> categories = categoryService.list(Wrappers.<MallCategory>lambdaQuery()
                .eq(MallCategory::getStatus, true)
                .and(w -> w.eq(MallCategory::getId, cateId)
                        .or().like(MallCategory::getPath, "%/" + cateId + "/%")));
        if (categories.isEmpty()) {
            return String.valueOf(cateId);
        }
        return categories.stream().map(category -> String.valueOf(category.getId()))
                .collect(Collectors.joining(","));
    }

    private AppProductVo toProductVo(MallProduct product, int discount) {
        AppProductVo vo = new AppProductVo();
        vo.setId(product.getId());
        vo.setImage(product.getImage());
        vo.setStoreName(product.getStoreName());
        vo.setPrice(product.getPrice());
        vo.setOtPrice(product.getOtPrice());
        vo.setSales(product.getSales());
        vo.setStock(product.getStock());
        vo.setUnitName(product.getUnitName());
        vo.setMemberDiscount(discount);
        vo.setMemberPrice(memberPrice(product.getPrice(), discount));
        return vo;
    }

    private AppProductVo toAppProductVo(ProductVo product, int discount) {
        AppProductVo vo = new AppProductVo();
        vo.setId(product.getId());
        vo.setImage(product.getImage());
        vo.setStoreName(product.getStoreName());
        vo.setPrice(product.getPrice());
        vo.setOtPrice(product.getOtPrice());
        vo.setSales(product.getSales());
        vo.setStock(product.getStock());
        vo.setMemberDiscount(discount);
        vo.setMemberPrice(memberPrice(product.getPrice(), discount));
        return vo;
    }

    private AppSkuVo toSkuVo(ProductSkuVo sku, int discount) {
        AppSkuVo vo = new AppSkuVo();
        vo.setId(sku.getId());
        vo.setSuk(sku.getSuk());
        vo.setStock(sku.getStock());
        vo.setPrice(sku.getPrice());
        vo.setImage(sku.getImage());
        vo.setOtPrice(sku.getOtPrice());
        vo.setAttrValue(sku.getAttrValue());
        vo.setIsDefault(sku.getIsDefault());
        vo.setMemberPrice(memberPrice(sku.getPrice(), discount));
        return vo;
    }
}