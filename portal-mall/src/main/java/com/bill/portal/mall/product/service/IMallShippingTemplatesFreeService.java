package com.bill.portal.mall.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.product.dto.FreightFreeItem;
import com.bill.portal.mall.product.entity.MallShippingTemplatesFree;
import com.bill.portal.mall.product.vo.FreightFreeGroupVo;

import java.util.List;

/**
 * 运费模板包邮规则 Service
 */
public interface IMallShippingTemplatesFreeService extends IService<MallShippingTemplatesFree> {

    /**
     * 按前端提交的包邮区域数据落库：每个城市一行，同一行数据（同 uniqid）为一组
     */
    boolean saveAll(List<FreightFreeItem> items, Long tempId);

    /**
     * 删除模板下的全部包邮规则（逻辑删除）
     */
    boolean deleteByTempId(Long tempId);

    /**
     * 按分组（uniqid）聚合模板的包邮规则，title 为组内城市路径的逗号拼接
     */
    List<FreightFreeGroupVo> listGroup(Long tempId);
}
