package com.bill.portal.mall.decorate.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.decorate.entity.MallDecorateThemePage;
import com.bill.portal.mall.decorate.mapper.MallDecorateThemePageMapper;
import com.bill.portal.mall.decorate.service.IMallDecorateThemePageService;
import com.bill.portal.mall.decorate.util.DecorateDefaultTemplate;
import com.bill.portal.mall.decorate.util.DecoratePageTypes;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 装修主题页面 Service 实现
 */
@Service
@RequiredArgsConstructor
public class MallDecorateThemePageServiceImpl
        extends ServiceImpl<MallDecorateThemePageMapper, MallDecorateThemePage>
        implements IMallDecorateThemePageService {

    private final DecorateDefaultTemplate defaultTemplate;

    @Override
    public List<MallDecorateThemePage> listByTheme(Long themeId) {
        return super.list(Wrappers.<MallDecorateThemePage>lambdaQuery()
                .eq(MallDecorateThemePage::getThemeId, themeId));
    }

    @Override
    public MallDecorateThemePage getByThemeAndType(Long themeId, String type) {
        return super.getOne(Wrappers.<MallDecorateThemePage>lambdaQuery()
                .eq(MallDecorateThemePage::getThemeId, themeId)
                .eq(MallDecorateThemePage::getType, type)
                .last("limit 1"), false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveDefaultPages(Long themeId, List<String> types) {
        for (String type : types) {
            MallDecorateThemePage page = getByThemeAndType(themeId, type);
            boolean isNew = page == null;
            if (isNew) {
                page = new MallDecorateThemePage();
                page.setThemeId(themeId);
                page.setType(type);
            }
            page.setData(defaultTemplate.data(type));
            page.setImage("");
            page.setSourceThemeId(0L);
            // 页面的上次修改时间由业务显式写入：审计字段的自动填充只作用于带实体的更新
            page.setUpdateTime(LocalDateTime.now());
            if (isNew) {
                super.save(page);
            } else {
                super.updateById(page);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePage(Long themeId, String type, String data) {
        MallDecorateThemePage page = getByThemeAndType(themeId, type);
        if (page == null) {
            page = new MallDecorateThemePage();
            page.setThemeId(themeId);
            page.setType(type);
            page.setImage("");
            page.setData(data);
            page.setSourceThemeId(0L);
            page.setUpdateTime(LocalDateTime.now());
            super.save(page);
            return;
        }
        super.update(Wrappers.<MallDecorateThemePage>lambdaUpdate()
                .set(MallDecorateThemePage::getData, data)
                .set(MallDecorateThemePage::getSourceThemeId, 0L)
                .set(MallDecorateThemePage::getUpdateTime, LocalDateTime.now())
                .eq(MallDecorateThemePage::getId, page.getId()));
    }

    @Override
    public void saveImage(Long themeId, String type, String image) {
        MallDecorateThemePage page = getByThemeAndType(themeId, type);
        if (page == null) {
            throw new CheckedException("页面不存在");
        }
        super.update(Wrappers.<MallDecorateThemePage>lambdaUpdate()
                .set(MallDecorateThemePage::getImage, StringUtils.hasText(image) ? image : "")
                .eq(MallDecorateThemePage::getId, page.getId()));
    }

    @Override
    public void removeByTheme(Long themeId) {
        super.remove(Wrappers.<MallDecorateThemePage>lambdaQuery()
                .eq(MallDecorateThemePage::getThemeId, themeId));
    }

    @Override
    public Map<Long, String> coverMap(Collection<Long> themeIds) {
        if (themeIds == null || themeIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return super.list(Wrappers.<MallDecorateThemePage>lambdaQuery()
                        .select(MallDecorateThemePage::getThemeId, MallDecorateThemePage::getImage)
                        .eq(MallDecorateThemePage::getType, DecoratePageTypes.HOME)
                        .in(MallDecorateThemePage::getThemeId, themeIds))
                .stream()
                .filter(page -> StringUtils.hasText(page.getImage()))
                .collect(Collectors.toMap(MallDecorateThemePage::getThemeId, MallDecorateThemePage::getImage,
                        (a, b) -> a));
    }
}
