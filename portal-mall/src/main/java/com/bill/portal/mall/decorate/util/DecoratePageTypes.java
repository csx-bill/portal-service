package com.bill.portal.mall.decorate.util;

import java.util.List;

/**
 * 装修主题的页面类型
 */
public final class DecoratePageTypes {

    /** 商城首页 */
    public static final String HOME = "home";

    /** 商品分类页 */
    public static final String CATEGORY = "category";

    /** 商品详情页 */
    public static final String DETAIL = "detail";

    /** 个人中心页 */
    public static final String USER = "user";

    /** 主题风格（主题颜色 / 渐变颜色 / 辅助颜色） */
    public static final String THEME = "theme";

    /** 靠组件编排的页面 */
    public static final List<String> DIY_TYPES = List.of(HOME, CATEGORY, DETAIL, USER);

    /** 商城主题包含的全部页面（活动页由微页面承载） */
    public static final List<String> THEME_TYPES = List.of(HOME, CATEGORY, DETAIL, USER, THEME);

    private DecoratePageTypes() {
    }

    public static boolean isThemeType(String type) {
        return THEME_TYPES.contains(type);
    }
}
