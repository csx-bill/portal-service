package com.bill.portal.mall.decorate.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 装修主题导出内容
 */
@Data
@Schema(description = "装修主题导出内容")
public class DecorateThemeExportVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主题名称")
    private String title;

    @Schema(description = "主题简介")
    private String info;

    @Schema(description = "类型：theme 商城主题，micro 微页面")
    private String pageType;

    @Schema(description = "页面列表")
    private List<ExportPage> pages;

    /**
     * 导出的主题页面
     */
    @Data
    @Schema(description = "导出的主题页面")
    public static class ExportPage implements Serializable {

        private static final long serialVersionUID = 1L;

        @Schema(description = "页面：home 商城首页，category 商品分类页，detail 商品详情页，user 个人中心页，theme 主题风格")
        private String type;

        @Schema(description = "页面数据（JSON 对象原文）")
        private String data;

        @Schema(description = "页面封面")
        private String image;
    }
}
