package com.bill.portal.mall.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.user.entity.MallUserAddress;
import com.bill.portal.mall.user.req.UserAddressReq;

import java.util.List;

/**
 * 收货地址 Service（用户侧，按 uid 校验归属）
 */
public interface IMallUserAddressService extends IService<MallUserAddress> {

    /**
     * 地址列表，默认地址在前，id 倒序
     */
    List<MallUserAddress> listByUser(Long userId);

    /**
     * 地址详情（校验归属）
     */
    MallUserAddress detail(Long userId, Long id);

    /**
     * 默认地址（可能为空）
     */
    MallUserAddress getDefault(Long userId);

    /**
     * 新增 / 修改（默认地址互斥），返回地址 ID
     */
    Long save(Long userId, UserAddressReq req);

    /**
     * 删除（逻辑删除，校验归属）
     */
    void delete(Long userId, Long id);

    /**
     * 设置默认地址（互斥）
     */
    void setDefault(Long userId, Long id);
}