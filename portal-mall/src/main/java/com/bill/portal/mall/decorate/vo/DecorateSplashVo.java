package com.bill.portal.mall.decorate.vo;

import com.bill.portal.mall.decorate.dto.SplashAdItem;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 开屏广告
 */
@Data
@Schema(description = "开屏广告")
public class DecorateSplashVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "是否开启")
    private Boolean status;

    @Schema(description = "广告展示时长（秒）")
    private Integer showTime;

    @Schema(description = "广告展示间隔（小时），0 表示每次进入都展示")
    private Integer showInterval;

    @Schema(description = "广告列表，按顺序展示")
    private List<SplashAdItem> ads;
}
