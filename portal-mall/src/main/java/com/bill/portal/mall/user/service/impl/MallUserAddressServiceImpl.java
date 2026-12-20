package com.bill.portal.mall.user.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.user.entity.MallUserAddress;
import com.bill.portal.mall.user.mapper.MallUserAddressMapper;
import com.bill.portal.mall.user.req.UserAddressReq;
import com.bill.portal.mall.user.service.IMallUserAddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 收货地址 Service 实现
 * <p>
 * 所有读写按 userId 校验归属；默认地址互斥（设置新的默认时清掉旧的）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallUserAddressServiceImpl extends ServiceImpl<MallUserAddressMapper, MallUserAddress>
        implements IMallUserAddressService {

    @Override
    public List<MallUserAddress> listByUser(Long userId) {
        return super.list(Wrappers.<MallUserAddress>lambdaQuery()
                .eq(MallUserAddress::getUserId, userId)
                .orderByDesc(MallUserAddress::getIsDefault)
                .orderByDesc(MallUserAddress::getId));
    }

    @Override
    public MallUserAddress detail(Long userId, Long id) {
        return requireOwn(userId, id);
    }

    @Override
    public MallUserAddress getDefault(Long userId) {
        return super.getOne(Wrappers.<MallUserAddress>lambdaQuery()
                .eq(MallUserAddress::getUserId, userId)
                .eq(MallUserAddress::getIsDefault, true)
                .orderByDesc(MallUserAddress::getId)
                .last("limit 1"), false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long save(Long userId, UserAddressReq req) {
        boolean isDefault = Boolean.TRUE.equals(req.getIsDefault());
        if (req.getId() != null) {
            MallUserAddress exist = requireOwn(userId, req.getId());
            if (isDefault) {
                clearDefault(userId);
            }
            applyReq(exist, req, isDefault);
            super.updateById(exist);
            return exist.getId();
        }
        // 首条地址自动设为默认
        long count = super.count(Wrappers.<MallUserAddress>lambdaQuery()
                .eq(MallUserAddress::getUserId, userId));
        if (isDefault || count == 0) {
            clearDefault(userId);
            isDefault = true;
        }
        MallUserAddress row = new MallUserAddress();
        row.setUserId(userId);
        applyReq(row, req, isDefault);
        super.save(row);
        return row.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId, Long id) {
        requireOwn(userId, id);
        super.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long userId, Long id) {
        requireOwn(userId, id);
        clearDefault(userId);
        MallUserAddress update = new MallUserAddress();
        update.setId(id);
        update.setIsDefault(true);
        super.updateById(update);
    }

    private void applyReq(MallUserAddress row, UserAddressReq req, boolean isDefault) {
        row.setRealName(req.getRealName());
        row.setPhone(req.getPhone());
        row.setProvince(req.getProvince());
        row.setCity(req.getCity());
        row.setCityId(req.getCityId() == null ? 0 : req.getCityId());
        row.setDistrict(req.getDistrict());
        row.setDetail(req.getDetail());
        row.setIsDefault(isDefault);
    }

    private void clearDefault(Long userId) {
        super.update(Wrappers.<MallUserAddress>lambdaUpdate()
                .set(MallUserAddress::getIsDefault, false)
                .eq(MallUserAddress::getUserId, userId)
                .eq(MallUserAddress::getIsDefault, true));
    }

    private MallUserAddress requireOwn(Long userId, Long id) {
        MallUserAddress row = super.getById(id);
        if (row == null || !row.getUserId().equals(userId)) {
            throw new CheckedException("收货地址不存在");
        }
        return row;
    }
}