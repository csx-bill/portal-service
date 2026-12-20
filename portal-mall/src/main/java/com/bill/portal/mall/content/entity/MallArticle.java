package com.bill.portal.mall.content.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文章资讯
 */
@Data
@TableName("mall_article")
@Schema(description = "文章资讯")
public class MallArticle extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String title;

    private String author;

    private String cover;

    private String summary;

    private String content;

    /** 状态：true 发布，false 草稿 */
    private Boolean status;

    private Integer sort;

    /** 浏览量 */
    private Integer views;

    private LocalDateTime publishTime;

    private Long tenantId;
}
