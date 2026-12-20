package com.bill.portal.mall.content.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 语言配置保存
 */
@Data
@Schema(description = "语言配置保存")
public class I18nConfigSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请选择默认语言")
    @Schema(description = "后台默认语言：zh-CN / en-US")
    private String defaultLocale;
}
