package com.bill.portal.mall.product.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.entity.MallProductGuarantee;
import com.bill.portal.mall.product.mapper.MallProductGuaranteeMapper;
import com.bill.portal.mall.product.mapper.MallProductMapper;
import com.bill.portal.mall.product.req.ProductGuaranteeReq;
import com.bill.portal.mall.product.service.IMallProductGuaranteeService;
import com.bill.portal.mall.product.vo.ProductGuaranteeVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 商品保障服务 Service 实现
 * <p>
 * 「是否被商品使用」直接查商品表，避免与商品 Service 互相注入
 */
@Service
@RequiredArgsConstructor
public class MallProductGuaranteeServiceImpl extends ServiceImpl<MallProductGuaranteeMapper, MallProductGuarantee>
        implements IMallProductGuaranteeService {

    private final MallProductMapper productMapper;

    @Override
    public List<ProductGuaranteeVo> list(Boolean isShow) {
        List<MallProductGuarantee> list = super.list(Wrappers.<MallProductGuarantee>lambdaQuery()
                .eq(Boolean.TRUE.equals(isShow), MallProductGuarantee::getIsShow, true)
                .orderByDesc(MallProductGuarantee::getSort));
        List<ProductGuaranteeVo> result = new ArrayList<>();
        for (MallProductGuarantee guarantee : list) {
            ProductGuaranteeVo vo = new ProductGuaranteeVo();
            BeanUtil.copyProperties(guarantee, vo);
            result.add(vo);
        }
        return result;
    }

    @Override
    public Long add(ProductGuaranteeReq req) {
        validateName(req.getName());
        MallProductGuarantee guarantee = new MallProductGuarantee();
        BeanUtil.copyProperties(req, guarantee);
        guarantee.setId(null);
        if (req.getIsShow() == null) {
            guarantee.setIsShow(true);
        }
        super.save(guarantee);
        return guarantee.getId();
    }

    @Override
    public void delete(Long id) {
        MallProductGuarantee guarantee = getByIdException(id);
        if (countUsedProduct(guarantee.getId()) > 0) {
            throw new CheckedException("商品保障服务已使用，无法删除");
        }
        super.removeById(id);
    }

    @Override
    public void edit(ProductGuaranteeReq req) {
        if (req.getId() == null) {
            throw new CheckedException("保障服务id不能为空");
        }
        MallProductGuarantee old = getByIdException(req.getId());
        if (!old.getName().equals(req.getName())) {
            validateName(req.getName());
        }
        MallProductGuarantee guarantee = new MallProductGuarantee();
        BeanUtil.copyProperties(req, guarantee);
        super.updateById(guarantee);
    }

    @Override
    public void updateShowStatus(Long id) {
        MallProductGuarantee guarantee = getByIdException(id);
        super.update(Wrappers.<MallProductGuarantee>lambdaUpdate()
                .set(MallProductGuarantee::getIsShow, !Boolean.TRUE.equals(guarantee.getIsShow()))
                .eq(MallProductGuarantee::getId, id));
    }

    @Override
    public List<ProductGuaranteeVo> findByIdList(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return new ArrayList<>();
        }
        return super.list(Wrappers.<MallProductGuarantee>lambdaQuery()
                        .eq(MallProductGuarantee::getIsShow, true)
                        .in(MallProductGuarantee::getId, ids)
                        .orderByDesc(MallProductGuarantee::getSort))
                .stream()
                .map(guarantee -> {
                    ProductGuaranteeVo vo = new ProductGuaranteeVo();
                    BeanUtil.copyProperties(guarantee, vo);
                    return vo;
                })
                .toList();
    }

    private MallProductGuarantee getByIdException(Long id) {
        MallProductGuarantee guarantee = super.getById(id);
        if (guarantee == null) {
            throw new CheckedException("商品保障服务不存在");
        }
        return guarantee;
    }

    /**
     * 保障服务名称唯一（已删除的不参与比较，逻辑删除条件由框架自动追加）
     */
    private void validateName(String name) {
        if (StringUtils.hasText(name)
                && super.count(Wrappers.<MallProductGuarantee>lambdaQuery().eq(MallProductGuarantee::getName, name)) > 0) {
            throw new CheckedException("保障服务名称已存在");
        }
    }

    /**
     * 使用该保障服务的商品数（guarantee_ids 为英文逗号拼接的 id 串）
     */
    private int countUsedProduct(Long guaranteeId) {
        return productMapper.selectCount(Wrappers.<MallProduct>lambdaQuery()
                .apply("find_in_set({0}, guarantee_ids)", guaranteeId)).intValue();
    }
}
