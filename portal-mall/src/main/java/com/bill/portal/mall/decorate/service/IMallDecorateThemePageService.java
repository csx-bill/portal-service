package com.bill.portal.mall.decorate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.decorate.entity.MallDecorateThemePage;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 装修主题页面 Service
 */
public interface IMallDecorateThemePageService extends IService<MallDecorateThemePage> {

    /**
     * 主题的全部页面
     */
    List<MallDecorateThemePage> listByTheme(Long themeId);

    /**
     * 主题的某个页面，没有时返回 null
     */
    MallDecorateThemePage getByThemeAndType(Long themeId, String type);

    /**
     * 按内置默认模板写入主题的指定页面（已存在则覆盖，封面与来源一并重置）
     */
    void saveDefaultPages(Long themeId, List<String> types);

    /**
     * 保存页面数据：页面已存在则覆盖并标记为自行编辑（保留封面），不存在则新增
     */
    void savePage(Long themeId, String type, String data);

    /**
     * 保存页面封面，传空表示清除
     */
    void saveImage(Long themeId, String type, String image);

    /**
     * 逻辑删除主题的全部页面
     */
    void removeByTheme(Long themeId);

    /**
     * 多个主题的首页封面：主题ID -> 封面地址
     */
    Map<Long, String> coverMap(Collection<Long> themeIds);
}
