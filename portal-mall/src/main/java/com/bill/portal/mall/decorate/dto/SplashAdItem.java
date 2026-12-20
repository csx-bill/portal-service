package com.bill.portal.mall.decorate.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 开屏广告图
 */
@Data
@Schema(description = "开屏广告图")
public class SplashAdItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @Size(max = 50, message = "广告名称不能超过50个字符")
    @Schema(description = "广告名称")
    private String name;

    @NotBlank(message = "请上传广告图")
    @Size(max = 500, message = "广告图地址长度不能超过500")
    @Schema(description = "广告图，建议尺寸 750 * 1334px")
    private String image;

    @Size(max = 500, message = "链接地址长度不能超过500")
    @Schema(description = "点击跳转的链接")
    private String link;
}
