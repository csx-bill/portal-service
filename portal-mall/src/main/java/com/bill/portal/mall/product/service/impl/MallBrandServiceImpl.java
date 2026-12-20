package com.bill.portal.mall.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.product.entity.MallBrand;
import com.bill.portal.mall.product.mapper.MallBrandMapper;
import com.bill.portal.mall.product.req.BrandSaveReq;
import com.bill.portal.mall.product.service.IMallBrandService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 商品品牌 Service 实现
 */
@Service
public class MallBrandServiceImpl extends ServiceImpl<MallBrandMapper, MallBrand>
        implements IMallBrandService {

    @Override
    public IPage<MallBrand> adminPage(Page<MallBrand> page, String name, Boolean status) {
        LambdaQueryWrapper<MallBrand> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.hasText(name), MallBrand::getName, name);
        lqw.eq(status != null, MallBrand::getStatus, status);
        lqw.orderByDesc(MallBrand::getSort).orderByDesc(MallBrand::getId);
        return super.page(page, lqw);
    }

    @Override
    public List<MallBrand> listAll() {
        return super.list(Wrappers.<MallBrand>lambdaQuery()
                .orderByDesc(MallBrand::getStatus)
                .orderByDesc(MallBrand::getSort)
                .orderByDesc(MallBrand::getId));
    }

    @Override
    public Long create(BrandSaveReq req) {
        checkNameUnique(req.getName(), null);
        MallBrand brand = new MallBrand();
        apply(brand, req);
        super.save(brand);
        return brand.getId();
    }

    @Override
    public void update(Long id, BrandSaveReq req) {
        MallBrand brand = super.getById(id);
        if (brand == null) {
            throw new CheckedException("品牌不存在");
        }
        checkNameUnique(req.getName(), id);
        apply(brand, req);
        super.updateById(brand);
    }

    @Override
    public void delete(Long id) {
        MallBrand brand = super.getById(id);
        if (brand == null) {
            throw new CheckedException("品牌不存在");
        }
        super.removeById(id);
    }

    private void apply(MallBrand brand, BrandSaveReq req) {
        brand.setName(req.getName().trim());
        brand.setLogo(req.getLogo() == null ? "" : req.getLogo().trim());
        brand.setSort(req.getSort() == null ? 0 : req.getSort());
        brand.setStatus(req.getStatus() == null || Boolean.TRUE.equals(req.getStatus()));
    }

    private void checkNameUnique(String name, Long excludeId) {
        long count = super.count(Wrappers.<MallBrand>lambdaQuery()
                .eq(MallBrand::getName, name.trim())
                .ne(excludeId != null, MallBrand::getId, excludeId));
        if (count > 0) {
            throw new CheckedException("品牌名称已存在");
        }
    }
}
