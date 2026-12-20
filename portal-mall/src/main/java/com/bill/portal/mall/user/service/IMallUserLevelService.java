package com.bill.portal.mall.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.user.entity.MallUserLevel;
import com.bill.portal.mall.user.req.UserLevelSaveReq;

import java.util.List;

/**
 * 会员等级规则 Service
 */
public interface IMallUserLevelService extends IService<MallUserLevel> {

    IPage<MallUserLevel> adminPage(Page<MallUserLevel> page, String name, Boolean status);

    List<MallUserLevel> listEnabled();

    /** 按成长值取当前等级，没有配置时返回 null */
    MallUserLevel levelForGrowth(int growth);

    /** 下一等级，没有时返回 null */
    MallUserLevel nextLevel(int growth);

    Long create(UserLevelSaveReq req);

    void update(Long id, UserLevelSaveReq req);

    void delete(Long id);
}
