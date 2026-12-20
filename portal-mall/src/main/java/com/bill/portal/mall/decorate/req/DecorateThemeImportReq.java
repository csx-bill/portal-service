package com.bill.portal.mall.decorate.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 装修主题导入请求（与导出结构一致）
 */
@Data
@Schema(description = "装修主题导入请求")
public class DecorateThemeImportReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Size(max = 100, message = "主题名称不能超过100个字符")
    @Schema(description = "主题名称，不传时默认为「导入主题」")
    private String title;

    @Size(max = 255, message = "主题简介不能超过255个字符")
    @Schema(description = "主题简介")
    private String info;

    @Pattern(regexp = "theme|micro", message = "未知的主题类型")
    @Schema(description = "类型：theme 商城主题（默认），micro 微页面")
    private String pageType;

    @Valid
    @NotEmpty(message = "导入的主题没有任何页面")
    @Size(max = 5, message = "页面数量不正确")
    @Schema(description = "页面列表")
    private List<ImportPage> pages;

    /**
     * 导入的主题页面
     */
    @Data
    @Schema(description = "导入的主题页面")
    public static class ImportPage implements Serializable {

        private static final long serialVersionUID = 1L;

        @NotBlank(message = "页面类型不能为空")
        @Schema(description = "页面：home 商城首页，category 商品分类页，detail 商品详情页，user 个人中心页，theme 主题风格")
        private String type;

        @NotBlank(message = "页面数据不能为空")
        @Size(max = 4_000_000, message = "页面数据过大")
        @Schema(description = "页面数据（JSON 对象原文）")
        private String data;

        @Size(max = 500, message = "封面地址长度不能超过500")
        @Schema(description = "页面封面")
        private String image;
    }
}
