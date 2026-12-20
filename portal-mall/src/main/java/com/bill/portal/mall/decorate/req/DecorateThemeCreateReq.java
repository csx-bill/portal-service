package com.bill.portal.mall.decorate.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 装修主题新增请求
 */
@Data
@Schema(description = "装修主题新增请求")
public class DecorateThemeCreateReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "主题名称不能为空")
    @Size(max = 100, message = "主题名称不能超过100个字符")
    @Schema(description = "主题名称")
    private String title;

    @Size(max = 255, message = "主题简介不能超过255个字符")
    @Schema(description = "主题简介")
    private String info;

    @Pattern(regexp = "theme|micro", message = "未知的主题类型")
    @Schema(description = "类型：theme 商城主题（默认），micro 微页面")
    private String pageType;

    @Schema(description = "作为模板的主题ID：传了则整套复制该主题的页面")
    private Long sourceThemeId;
}
