package com.bill.portal.mall.product.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.product.dto.FreightFreeItem;
import com.bill.portal.mall.product.dto.FreightRegionItem;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.entity.MallShippingTemplates;
import com.bill.portal.mall.product.mapper.MallProductMapper;
import com.bill.portal.mall.product.mapper.MallShippingTemplatesMapper;
import com.bill.portal.mall.product.req.FreightReq;
import com.bill.portal.mall.product.req.KeywordsQuery;
import com.bill.portal.mall.product.service.IMallShippingTemplatesFreeService;
import com.bill.portal.mall.product.service.IMallShippingTemplatesRegionService;
import com.bill.portal.mall.product.service.IMallShippingTemplatesService;
import com.bill.portal.mall.product.vo.FreightFreeGroupVo;
import com.bill.portal.mall.product.vo.FreightInfoVo;
import com.bill.portal.mall.product.vo.FreightRegionGroupVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 运费模板 Service 实现
 * <p>
 * appoint 包邮类型：0 全国包邮（无区域数据），1 部分包邮（有区域运费），2 不包邮（首行为默认运费，另有包邮规则）
 */
@Service
@RequiredArgsConstructor
public class MallShippingTemplatesServiceImpl
        extends ServiceImpl<MallShippingTemplatesMapper, MallShippingTemplates>
        implements IMallShippingTemplatesService {

    private final IMallShippingTemplatesRegionService regionService;

    private final IMallShippingTemplatesFreeService freeService;

    private final MallProductMapper productMapper;

    @Override
    public IPage<MallShippingTemplates> page(Page<MallShippingTemplates> page, KeywordsQuery query) {
        return super.page(page, Wrappers.<MallShippingTemplates>lambdaQuery()
                .like(StringUtils.hasText(query.getKeywords()), MallShippingTemplates::getName, query.getKeywords())
                .orderByDesc(MallShippingTemplates::getSort)
                .orderByDesc(MallShippingTemplates::getId));
    }

    @Override
    public FreightInfoVo info(Long id) {
        MallShippingTemplates templates = getByIdException(id);
        FreightInfoVo vo = new FreightInfoVo();
        BeanUtil.copyProperties(templates, vo);
        if (templates.getAppoint() == 0) {
            return vo;
        }
        // 标题加方括号后成为「路径数组的 JSON 字符串」，前端直接 JSON.parse 回显到级联选择器
        List<FreightRegionGroupVo> regionList = regionService.listGroup(id);
        regionList.forEach(region -> region.setTitle("[" + region.getTitle() + "]"));
        vo.setRegionList(regionList);
        if (templates.getAppoint() == 2) {
            List<FreightFreeGroupVo> freeList = freeService.listGroup(id);
            freeList.forEach(free -> free.setTitle("[" + free.getTitle() + "]"));
            vo.setFreeList(freeList);
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(FreightReq req) {
        if (existsName(req.getName())) {
            throw new CheckedException("模板名称已存在,请更换模板名称!");
        }
        List<FreightRegionItem> regionList = req.getShippingTemplatesRegionRequestList();
        List<FreightFreeItem> freeList = req.getShippingTemplatesFreeRequestList();
        if (req.getAppoint() == 2 && CollUtil.isEmpty(regionList)) {
            throw new CheckedException("不包邮，最少需要一条公共区域运费数据");
        }
        MallShippingTemplates templates = new MallShippingTemplates();
        templates.setName(req.getName());
        templates.setSort(req.getSort());
        templates.setType(req.getType());
        templates.setAppoint(req.getAppoint());
        super.save(templates);
        if (templates.getAppoint() != 0 && CollUtil.isNotEmpty(regionList)) {
            regionService.saveAll(regionList, templates.getId());
        }
        if (templates.getAppoint() == 2 && CollUtil.isNotEmpty(freeList)) {
            freeService.saveAll(freeList, templates.getId());
        }
        return templates.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, FreightReq req) {
        MallShippingTemplates templates = getByIdException(id);
        List<FreightRegionItem> regionList = req.getShippingTemplatesRegionRequestList();
        List<FreightFreeItem> freeList = req.getShippingTemplatesFreeRequestList();
        if (req.getAppoint() == 2 && CollUtil.isEmpty(regionList)) {
            throw new CheckedException("不包邮，最少需要一条公共区域运费数据");
        }
        if (!templates.getName().equals(req.getName()) && existsName(req.getName())) {
            throw new CheckedException("模板名称已存在,请更换模板名称!");
        }
        // 原模板有区域数据时先清空，再按提交内容整体覆盖
        if (templates.getAppoint() != 0) {
            regionService.deleteByTempId(id);
        }
        if (templates.getAppoint() == 2) {
            freeService.deleteByTempId(id);
        }
        templates.setName(req.getName());
        templates.setSort(req.getSort());
        templates.setType(req.getType());
        templates.setAppoint(req.getAppoint());
        super.updateById(templates);
        if (CollUtil.isNotEmpty(regionList)) {
            regionService.saveAll(regionList, templates.getId());
        }
        if (templates.getAppoint() == 2 && CollUtil.isNotEmpty(freeList)) {
            freeService.saveAll(freeList, templates.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getByIdException(id);
        if (productMapper.selectCount(Wrappers.<MallProduct>lambdaQuery()
                .eq(MallProduct::getTempId, id)) > 0) {
            throw new CheckedException("有商品使用此运费模板，无法删除");
        }
        regionService.deleteByTempId(id);
        freeService.deleteByTempId(id);
        super.removeById(id);
    }

    private boolean existsName(String name) {
        return StringUtils.hasText(name)
                && super.count(Wrappers.<MallShippingTemplates>lambdaQuery()
                .eq(MallShippingTemplates::getName, name)) > 0;
    }

    private MallShippingTemplates getByIdException(Long id) {
        MallShippingTemplates templates = super.getById(id);
        if (templates == null) {
            throw new CheckedException("运费模板不存在");
        }
        return templates;
    }
}
