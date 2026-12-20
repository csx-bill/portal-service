package com.bill.portal.mall.decorate.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.decorate.entity.MallDecorateTheme;
import com.bill.portal.mall.decorate.entity.MallDecorateThemePage;
import com.bill.portal.mall.decorate.mapper.MallDecorateThemeMapper;
import com.bill.portal.mall.decorate.req.DecorateThemeCreateReq;
import com.bill.portal.mall.decorate.req.DecorateThemeImportReq;
import com.bill.portal.mall.decorate.req.DecorateThemeInfoReq;
import com.bill.portal.mall.decorate.req.DecorateThemePageFromReq;
import com.bill.portal.mall.decorate.req.DecorateThemePageImageReq;
import com.bill.portal.mall.decorate.req.DecorateThemePageQuery;
import com.bill.portal.mall.decorate.req.DecorateThemePageSaveReq;
import com.bill.portal.mall.decorate.service.IMallDecorateThemePageService;
import com.bill.portal.mall.decorate.service.IMallDecorateThemeService;
import com.bill.portal.mall.decorate.util.DecorateJson;
import com.bill.portal.mall.decorate.util.DecoratePageTypes;
import com.bill.portal.mall.decorate.vo.DecorateThemeExportVo;
import com.bill.portal.mall.decorate.vo.DecorateThemePageVo;
import com.bill.portal.mall.decorate.vo.DecorateThemeVo;
import com.bill.portal.mall.decorate.vo.DecorateUsingThemeVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 装修主题 Service 实现
 */
@Service
@RequiredArgsConstructor
public class MallDecorateThemeServiceImpl extends ServiceImpl<MallDecorateThemeMapper, MallDecorateTheme>
        implements IMallDecorateThemeService {

    /** 商城主题 */
    public static final String PAGE_TYPE_THEME = "theme";

    /** 微页面 */
    public static final String PAGE_TYPE_MICRO = "micro";

    private static final String DEFAULT_TITLE = "默认主题";

    private static final String UNTITLED = "未命名主题";

    private static final String IMPORTED_TITLE = "导入主题";

    /** 商城主题页上展示的页面，按展示顺序 */
    private static final List<String> USING_PAGE_TYPES =
            List.of(DecoratePageTypes.HOME, DecoratePageTypes.CATEGORY,
                    DecoratePageTypes.DETAIL, DecoratePageTypes.USER);

    private final IMallDecorateThemePageService themePageService;

    // ==================================== 查询 ====================================

    @Override
    public IPage<DecorateThemeVo> page(Page<MallDecorateTheme> page, DecorateThemePageQuery query) {
        String pageType = normalizePageType(query.getPageType());
        IPage<MallDecorateTheme> result = super.page(page, Wrappers.<MallDecorateTheme>lambdaQuery()
                .eq(MallDecorateTheme::getPageType, pageType)
                .like(StringUtils.hasText(query.getTitle()), MallDecorateTheme::getTitle, query.getTitle())
                .orderByDesc(MallDecorateTheme::getId));
        List<MallDecorateTheme> themes = result.getRecords();
        if (themes.isEmpty()) {
            return result.convert(theme -> toVo(theme, ""));
        }
        Map<Long, String> covers = themePageService.coverMap(themes.stream().map(MallDecorateTheme::getId).toList());
        return result.convert(theme -> toVo(theme, covers.getOrDefault(theme.getId(), "")));
    }

    @Override
    public DecorateUsingThemeVo using() {
        MallDecorateTheme theme = getUsingTheme();
        if (theme == null) {
            theme = ensureDefaultTheme();
        }
        List<MallDecorateThemePage> pages = themePageService.listByTheme(theme.getId());
        Map<String, MallDecorateThemePage> pageMap = pages.stream()
                .collect(Collectors.toMap(MallDecorateThemePage::getType, Function.identity(), (a, b) -> a));

        DecorateUsingThemeVo vo = new DecorateUsingThemeVo();
        vo.setId(theme.getId());
        vo.setTitle(theme.getTitle());
        vo.setInfo(theme.getInfo());
        MallDecorateThemePage style = pageMap.get(DecoratePageTypes.THEME);
        String styleData = style == null ? "" : style.getData();
        vo.setThemeColor(DecorateJson.topText(styleData, "theme_color"));
        vo.setGradientColor(DecorateJson.topText(styleData, "gradient_color"));
        vo.setSubColor(DecorateJson.topText(styleData, "sub_color"));

        // 更换来的页面记着来源主题，卡片上显示来源主题的名称
        Set<Long> sourceIds = pages.stream()
                .map(MallDecorateThemePage::getSourceThemeId)
                .filter(sourceId -> sourceId != null && sourceId > 0)
                .collect(Collectors.toSet());
        Map<Long, String> sourceTitles = sourceIds.isEmpty()
                ? Map.of()
                : super.listByIds(sourceIds).stream()
                .collect(Collectors.toMap(MallDecorateTheme::getId, MallDecorateTheme::getTitle, (a, b) -> a));

        boolean confuse = false;
        List<DecorateUsingThemeVo.PageInfo> pageInfos = new ArrayList<>();
        for (String type : USING_PAGE_TYPES) {
            MallDecorateThemePage page = pageMap.get(type);
            long sourceThemeId = page == null || page.getSourceThemeId() == null ? 0L : page.getSourceThemeId();
            DecorateUsingThemeVo.PageInfo info = new DecorateUsingThemeVo.PageInfo();
            info.setType(type);
            info.setTitle(sourceThemeId > 0 ? sourceTitles.getOrDefault(sourceThemeId, "") : theme.getTitle());
            info.setImage(DecoratePageTypes.HOME.equals(type) && page != null ? page.getImage() : "");
            info.setSourceThemeId(sourceThemeId);
            info.setUpdateTime(page == null ? null : page.getUpdateTime());
            confuse = confuse || sourceThemeId > 0;
            pageInfos.add(info);
        }
        vo.setConfuse(confuse);
        vo.setPages(pageInfos);
        return vo;
    }

    @Override
    public DecorateThemeVo info(Long id) {
        MallDecorateTheme theme = requireTheme(id);
        return toVo(theme, themePageService.coverMap(List.of(theme.getId())).getOrDefault(theme.getId(), ""));
    }

    @Override
    public DecorateThemePageVo page(Long id, String type) {
        MallDecorateTheme theme = requireTheme(id);
        String pageType = normalizeType(type);
        checkPageAllowed(theme, pageType);
        MallDecorateThemePage page = themePageService.getByThemeAndType(id, pageType);
        if (page == null) {
            throw new CheckedException("页面不存在");
        }
        DecorateThemePageVo vo = new DecorateThemePageVo();
        vo.setThemeId(id);
        vo.setType(page.getType());
        vo.setData(page.getData());
        vo.setImage(DecoratePageTypes.HOME.equals(pageType) ? page.getImage() : "");
        vo.setSourceThemeId(page.getSourceThemeId());
        vo.setUpdateTime(page.getUpdateTime());
        return vo;
    }

    // ==================================== 新增 / 修改 ====================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(DecorateThemeCreateReq req) {
        String pageType = normalizePageType(req.getPageType());
        MallDecorateTheme theme = new MallDecorateTheme();
        theme.setTitle(req.getTitle().trim());
        theme.setInfo(StringUtils.hasText(req.getInfo()) ? req.getInfo() : "");
        theme.setPageType(pageType);
        theme.setIsUse(false);
        theme.setIsDefault(false);
        super.save(theme);
        initPages(theme, req.getSourceThemeId());
        return theme.getId();
    }

    @Override
    public void updateInfo(Long id, DecorateThemeInfoReq req) {
        MallDecorateTheme theme = requireTheme(id);
        theme.setTitle(req.getTitle().trim());
        theme.setInfo(StringUtils.hasText(req.getInfo()) ? req.getInfo() : "");
        super.updateById(theme);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long savePage(DecorateThemePageSaveReq req) {
        String type = normalizeType(req.getType());
        DecorateJson.requireObject(req.getData(), "页面数据");
        Long id = req.getId();
        if (id == null) {
            // 另存模版 / 新主题第一次保存：以当前这一页新建一个主题
            MallDecorateTheme theme = new MallDecorateTheme();
            Long sourceThemeId = req.getSourceThemeId();
            MallDecorateTheme source = sourceThemeId == null ? null : requireTheme(sourceThemeId);
            // 沿用模板主题的名称和简介；另存时填了名称就用填写的，没有模板主题时叫「未命名主题」
            String templateTitle = source != null && StringUtils.hasText(source.getTitle()) ? source.getTitle() : UNTITLED;
            theme.setTitle(StringUtils.hasText(req.getTitle()) ? req.getTitle().trim() : templateTitle);
            theme.setInfo(source == null || source.getInfo() == null ? "" : source.getInfo());
            theme.setPageType(normalizePageType(req.getPageType()));
            theme.setIsUse(false);
            theme.setIsDefault(false);
            super.save(theme);
            initPages(theme, sourceThemeId);
            id = theme.getId();
        }
        checkPageAllowed(requireTheme(id), type);
        themePageService.savePage(id, type, req.getData());
        return id;
    }

    @Override
    public void savePageImage(Long id, DecorateThemePageImageReq req) {
        String type = normalizeType(req.getType());
        if (DecoratePageTypes.THEME.equals(type)) {
            throw new CheckedException("主题风格没有封面");
        }
        // 主图（封面）只属于商城首页；其他页面历史主图允许传空清理，但不再允许设置
        if (!DecoratePageTypes.HOME.equals(type) && StringUtils.hasText(req.getImage())) {
            throw new CheckedException("只有商城首页可以设置主图");
        }
        checkPageAllowed(requireTheme(id), type);
        themePageService.saveImage(id, type, homeImageOf(type, req.getImage()));
    }

    // ==================================== 使用 / 更换 / 还原 / 删除 ====================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void use(Long id) {
        MallDecorateTheme theme = requireTheme(id);
        if (!PAGE_TYPE_THEME.equals(theme.getPageType())) {
            throw new CheckedException("微页面不能设为商城主题");
        }
        // 同一时间只有一个商城主题在使用
        super.update(Wrappers.<MallDecorateTheme>lambdaUpdate()
                .set(MallDecorateTheme::getIsUse, false)
                .eq(MallDecorateTheme::getPageType, PAGE_TYPE_THEME)
                .eq(MallDecorateTheme::getIsUse, true));
        super.update(Wrappers.<MallDecorateTheme>lambdaUpdate()
                .set(MallDecorateTheme::getIsUse, true)
                .set(MallDecorateTheme::getUpdateTime, LocalDateTime.now())
                .eq(MallDecorateTheme::getId, theme.getId()));
    }

    @Override
    public void usePageFrom(Long id, DecorateThemePageFromReq req) {
        MallDecorateTheme theme = requireTheme(id);
        String type = normalizeType(req.getType());
        checkPageAllowed(theme, type);
        // 用自己的页面更换自己，只会把自有页面错记成「取自别的主题」
        if (id.equals(req.getSourceThemeId())) {
            throw new CheckedException("来源主题不能是当前主题");
        }
        requireTheme(req.getSourceThemeId());
        MallDecorateThemePage source = themePageService.getByThemeAndType(req.getSourceThemeId(), type);
        if (source == null) {
            throw new CheckedException("来源主题没有这个页面");
        }
        MallDecorateThemePage target = themePageService.getByThemeAndType(id, type);
        LocalDateTime now = LocalDateTime.now();
        String image = homeImageOf(type, source.getImage());
        if (target == null) {
            target = new MallDecorateThemePage();
            target.setThemeId(id);
            target.setType(type);
            target.setData(source.getData());
            target.setImage(image);
            target.setSourceThemeId(req.getSourceThemeId());
            target.setUpdateTime(now);
            themePageService.save(target);
            return;
        }
        themePageService.lambdaUpdate()
                .set(MallDecorateThemePage::getData, source.getData())
                .set(MallDecorateThemePage::getImage, image)
                .set(MallDecorateThemePage::getSourceThemeId, req.getSourceThemeId())
                .set(MallDecorateThemePage::getUpdateTime, now)
                .eq(MallDecorateThemePage::getId, target.getId())
                .update();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restore(Long id) {
        MallDecorateTheme theme = requireTheme(id);
        themePageService.saveDefaultPages(id, pageTypes(theme));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        MallDecorateTheme theme = requireTheme(id);
        if (Boolean.TRUE.equals(theme.getIsDefault())) {
            throw new CheckedException("系统内置主题不能删除");
        }
        if (Boolean.TRUE.equals(theme.getIsUse())) {
            throw new CheckedException("使用中的主题不能删除");
        }
        themePageService.removeByTheme(id);
        super.removeById(id);
    }

    // ==================================== 导入 / 导出 ====================================

    @Override
    public DecorateThemeExportVo export(Long id) {
        MallDecorateTheme theme = requireTheme(id);
        DecorateThemeExportVo vo = new DecorateThemeExportVo();
        vo.setTitle(theme.getTitle());
        vo.setInfo(theme.getInfo());
        vo.setPageType(theme.getPageType());
        List<DecorateThemeExportVo.ExportPage> pages = new ArrayList<>();
        for (MallDecorateThemePage page : themePageService.listByTheme(id)) {
            DecorateThemeExportVo.ExportPage exportPage = new DecorateThemeExportVo.ExportPage();
            exportPage.setType(page.getType());
            exportPage.setData(page.getData());
            exportPage.setImage(homeImageOf(page.getType(), page.getImage()));
            pages.add(exportPage);
        }
        vo.setPages(pages);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long importTheme(DecorateThemeImportReq req) {
        MallDecorateTheme theme = new MallDecorateTheme();
        theme.setTitle(StringUtils.hasText(req.getTitle()) ? req.getTitle().trim() : IMPORTED_TITLE);
        theme.setInfo(StringUtils.hasText(req.getInfo()) ? req.getInfo() : "");
        theme.setPageType(normalizePageType(req.getPageType()));
        theme.setIsUse(false);
        theme.setIsDefault(false);
        super.save(theme);

        Set<String> imported = new HashSet<>();
        for (DecorateThemeImportReq.ImportPage item : req.getPages()) {
            String type = normalizeType(item.getType());
            checkPageAllowed(theme, type);
            if (!imported.add(type)) {
                throw new CheckedException("导入的主题里有重复的页面：" + type);
            }
            DecorateJson.requireObject(item.getData(), "页面数据");
            MallDecorateThemePage page = new MallDecorateThemePage();
            page.setThemeId(theme.getId());
            page.setType(type);
            page.setData(item.getData());
            page.setImage(homeImageOf(type, item.getImage()));
            page.setSourceThemeId(0L);
            page.setUpdateTime(LocalDateTime.now());
            themePageService.save(page);
        }
        return theme.getId();
    }

    // ==================================== 内部方法 ====================================

    /**
     * 当前使用的商城主题，没有时返回 null
     */
    private MallDecorateTheme getUsingTheme() {
        return super.getOne(Wrappers.<MallDecorateTheme>lambdaQuery()
                .eq(MallDecorateTheme::getPageType, PAGE_TYPE_THEME)
                .eq(MallDecorateTheme::getIsUse, true)
                .last("limit 1"), false);
    }

    /**
     * 保证租户有一套内置默认主题：没有时按默认模板创建，且此时没有其它主题在使用的话把它设为使用中
     */
    private synchronized MallDecorateTheme ensureDefaultTheme() {
        MallDecorateTheme theme = super.getOne(Wrappers.<MallDecorateTheme>lambdaQuery()
                .eq(MallDecorateTheme::getPageType, PAGE_TYPE_THEME)
                .eq(MallDecorateTheme::getIsDefault, true)
                .last("limit 1"), false);
        boolean hasUsing = getUsingTheme() != null;
        if (theme == null) {
            theme = new MallDecorateTheme();
            theme.setTitle(DEFAULT_TITLE);
            theme.setInfo("");
            theme.setPageType(PAGE_TYPE_THEME);
            theme.setIsUse(!hasUsing);
            theme.setIsDefault(true);
            super.save(theme);
            initPages(theme, null);
            return theme;
        }
        if (!hasUsing) {
            theme.setIsUse(true);
            super.updateById(theme);
        }
        return theme;
    }

    /**
     * 初始化主题的页面：给了模板主题就复制它的页面（模板里没有的页面用默认模板补齐），否则全部用默认模板
     */
    private void initPages(MallDecorateTheme theme, Long sourceThemeId) {
        List<String> types = pageTypes(theme);
        if (sourceThemeId == null || sourceThemeId <= 0) {
            themePageService.saveDefaultPages(theme.getId(), types);
            return;
        }
        MallDecorateTheme source = requireTheme(sourceThemeId);
        Set<String> copied = new HashSet<>();
        for (MallDecorateThemePage sourcePage : themePageService.listByTheme(source.getId())) {
            if (!types.contains(sourcePage.getType())) {
                continue;
            }
            MallDecorateThemePage page = new MallDecorateThemePage();
            page.setThemeId(theme.getId());
            page.setType(sourcePage.getType());
            page.setData(sourcePage.getData());
            page.setImage(homeImageOf(sourcePage.getType(), sourcePage.getImage()));
            page.setSourceThemeId(0L);
            page.setUpdateTime(LocalDateTime.now());
            themePageService.save(page);
            copied.add(sourcePage.getType());
        }
        List<String> missing = types.stream().filter(type -> !copied.contains(type)).toList();
        if (!missing.isEmpty()) {
            themePageService.saveDefaultPages(theme.getId(), missing);
        }
    }

    /**
     * 主题拥有的页面：微页面只有首页，商城主题是四个页面加主题风格
     */
    private List<String> pageTypes(MallDecorateTheme theme) {
        return PAGE_TYPE_MICRO.equals(theme.getPageType())
                ? List.of(DecoratePageTypes.HOME)
                : DecoratePageTypes.THEME_TYPES;
    }

    private void checkPageAllowed(MallDecorateTheme theme, String type) {
        if (PAGE_TYPE_MICRO.equals(theme.getPageType()) && !DecoratePageTypes.HOME.equals(type)) {
            throw new CheckedException("微页面只有一个页面");
        }
    }

    /**
     * 主题类型：空的按商城主题处理
     */
    private String normalizePageType(String pageType) {
        String value = StringUtils.hasText(pageType) ? pageType.trim() : PAGE_TYPE_THEME;
        if (!PAGE_TYPE_THEME.equals(value) && !PAGE_TYPE_MICRO.equals(value)) {
            throw new CheckedException("未知的主题类型");
        }
        return value;
    }

    /**
     * 页面类型：空的按商城首页处理
     */
    /** 只有商城首页保存主图（封面），其他页面一律保持为空 */
    private String homeImageOf(String type, String image) {
        return DecoratePageTypes.HOME.equals(type) && StringUtils.hasText(image) ? image : "";
    }

    private String normalizeType(String type) {
        String value = StringUtils.hasText(type) ? type.trim() : DecoratePageTypes.HOME;
        if (!DecoratePageTypes.isThemeType(value)) {
            throw new CheckedException("未知的页面类型");
        }
        return value;
    }

    private MallDecorateTheme requireTheme(Long id) {
        MallDecorateTheme theme = id == null ? null : super.getById(id);
        if (theme == null) {
            throw new CheckedException("主题不存在");
        }
        return theme;
    }

    private DecorateThemeVo toVo(MallDecorateTheme theme, String coverImage) {
        DecorateThemeVo vo = new DecorateThemeVo();
        vo.setId(theme.getId());
        vo.setTitle(theme.getTitle());
        vo.setInfo(theme.getInfo());
        vo.setPageType(theme.getPageType());
        vo.setIsUse(theme.getIsUse());
        vo.setIsDefault(theme.getIsDefault());
        vo.setCoverImage(coverImage);
        vo.setCreateTime(theme.getCreateTime());
        vo.setUpdateTime(theme.getUpdateTime());
        return vo;
    }
}
