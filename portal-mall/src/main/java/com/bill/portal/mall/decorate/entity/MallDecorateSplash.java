package com.bill.portal.mall.decorate.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.Jackson3TypeHandler;
import com.bill.portal.common.core.model.BaseEntity;
import com.bill.portal.mall.decorate.dto.SplashAdItem;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 开屏广告
 */
@Data
@TableName(value = "mall_decorate_splash", autoResultMap = true)
@Schema(description = "开屏广告")
public class MallDecorateSplash extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "是否开启")
    private Boolean status;

    @Schema(description = "广告展示时长（秒）")
    private Integer showTime;

    @Schema(description = "广告展示间隔（小时），0 表示每次进入都展示")
    private Integer showInterval;

    @Schema(description = "广告列表，按顺序展示")
    @TableField(typeHandler = Jackson3TypeHandler.class)
    private List<SplashAdItem> ads;

    @Schema(description = "租户ID")
    private Long tenantId;
}
