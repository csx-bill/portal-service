package com.bill.portal.mall.decorate.req;

import com.bill.portal.mall.decorate.dto.SplashAdItem;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 开屏广告保存请求
 */
@Data
@Schema(description = "开屏广告保存请求")
public class DecorateSplashReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请选择是否开启")
    @Schema(description = "是否开启")
    private Boolean status;

    @NotNull(message = "请填写广告展示时长")
    @Min(value = 1, message = "广告展示时长不能小于1秒")
    @Schema(description = "广告展示时长（秒）")
    private Integer showTime;

    @NotNull(message = "请填写广告展示间隔")
    @Min(value = 0, message = "广告展示间隔不能小于0")
    @Schema(description = "广告展示间隔（小时），0 表示每次进入都展示")
    private Integer showInterval;

    @Valid
    @Size(max = 5, message = "最多添加五张广告图")
    @Schema(description = "广告列表，按顺序展示")
    private List<SplashAdItem> ads;
}
