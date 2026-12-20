package com.bill.portal.mall.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.product.dto.FreightRegionItem;
import com.bill.portal.mall.product.entity.MallShippingTemplatesRegion;
import com.bill.portal.mall.product.vo.FreightRegionGroupVo;

import java.util.List;

/**
 * 运费模板指定区域费用 Service
 */
public interface IMallShippingTemplatesRegionService extends IService<MallShippingTemplatesRegion> {

    /**
     * 按前端提交的区域数据落库：每个城市一行，同一行数据（同 uniqid）为一组
     */
    boolean saveAll(List<FreightRegionItem> items, Long tempId);

    /**
     * 删除模板下的全部区域费用（逻辑删除）
     */
    boolean deleteByTempId(Long tempId);

    /**
     * 按分组（uniqid）聚合模板的区域费用，title 为组内城市路径的逗号拼接
     */
    List<FreightRegionGroupVo> listGroup(Long tempId);
}
