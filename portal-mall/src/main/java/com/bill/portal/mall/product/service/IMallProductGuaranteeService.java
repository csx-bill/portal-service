package com.bill.portal.mall.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.product.entity.MallProductGuarantee;
import com.bill.portal.mall.product.req.ProductGuaranteeReq;
import com.bill.portal.mall.product.vo.ProductGuaranteeVo;

import java.util.List;

/**
 * 商品保障服务 Service
 */
public interface IMallProductGuaranteeService extends IService<MallProductGuarantee> {

    /**
     * 保障服务列表（附使用商品数），isShow 为 true 时只返回显示中的
     */
    List<ProductGuaranteeVo> list(Boolean isShow);

    /**
     * 新增保障服务，名称重复时拒绝，返回保障服务ID
     */
    Long add(ProductGuaranteeReq req);

    /**
     * 删除保障服务（逻辑删除），有商品使用时拒绝
     */
    void delete(Long id);

    /**
     * 修改保障服务，名称变更时做重复校验
     */
    void edit(ProductGuaranteeReq req);

    /**
     * 切换显示状态
     */
    void updateShowStatus(Long id);

    /**
     * 按 id 集合获取显示中的保障服务
     */
    List<ProductGuaranteeVo> findByIdList(List<Long> ids);
}
