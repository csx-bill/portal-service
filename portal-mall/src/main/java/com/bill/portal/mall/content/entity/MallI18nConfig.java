package com.bill.portal.mall.content.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商城语言配置（按租户保存后台默认语言）
 */
@Data
@TableName("mall_i18n_config")
@Schema(description = "商城语言配置")
public class MallI18nConfig extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 后台默认语言：zh-CN / en-US */
    private String defaultLocale;

    private Long tenantId;
}
