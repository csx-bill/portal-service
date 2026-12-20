package com.bill.portal.mall.decorate.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.decorate.entity.MallDecorateTheme;
import com.bill.portal.mall.decorate.req.DecorateThemeCreateReq;
import com.bill.portal.mall.decorate.req.DecorateThemeImportReq;
import com.bill.portal.mall.decorate.req.DecorateThemeInfoReq;
import com.bill.portal.mall.decorate.req.DecorateThemePageFromReq;
import com.bill.portal.mall.decorate.req.DecorateThemePageImageReq;
import com.bill.portal.mall.decorate.req.DecorateThemePageQuery;
import com.bill.portal.mall.decorate.req.DecorateThemePageSaveReq;
import com.bill.portal.mall.decorate.vo.DecorateThemeExportVo;
import com.bill.portal.mall.decorate.vo.DecorateThemePageVo;
import com.bill.portal.mall.decorate.vo.DecorateThemeVo;
import com.bill.portal.mall.decorate.vo.DecorateUsingThemeVo;

/**
 * 装修主题 Service
 */
public interface IMallDecorateThemeService extends IService<MallDecorateTheme> {

    /**
     * 主题分页：按类型（商城主题 / 微页面）与名称过滤
     */
    IPage<DecorateThemeVo> page(Page<MallDecorateTheme> page, DecorateThemePageQuery query);

    /**
     * 当前使用的商城主题（附四个页面与主题风格）；租户还没有任何主题时初始化内置默认主题
     */
    DecorateUsingThemeVo using();

    /**
     * 主题详情
     */
    DecorateThemeVo info(Long id);

    /**
     * 主题的某个页面
     */
    DecorateThemePageVo page(Long id, String type);

    /**
     * 新增主题，可整套复制另一个主题的页面，返回主题ID
     */
    Long create(DecorateThemeCreateReq req);

    /**
     * 修改主题名称、简介
     */
    void updateInfo(Long id, DecorateThemeInfoReq req);

    /**
     * 保存主题的一个页面；主题ID 为空时新建主题（另存模版），返回主题ID
     */
    Long savePage(DecorateThemePageSaveReq req);

    /**
     * 保存页面封面
     */
    void savePageImage(Long id, DecorateThemePageImageReq req);

    /**
     * 使用主题：切换当前使用的商城主题
     */
    void use(Long id);

    /**
     * 单页更换：把来源主题的某个页面复制到当前主题
     */
    void usePageFrom(Long id, DecorateThemePageFromReq req);

    /**
     * 还原主题：各页面重置为内置默认模板
     */
    void restore(Long id);

    /**
     * 删除主题（系统内置、使用中的不能删除）
     */
    void delete(Long id);

    /**
     * 导出主题（名称、简介与全部页面数据）
     */
    DecorateThemeExportVo export(Long id);

    /**
     * 导入主题，返回新主题ID
     */
    Long importTheme(DecorateThemeImportReq req);
}
