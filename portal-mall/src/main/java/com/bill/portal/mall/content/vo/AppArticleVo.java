package com.bill.portal.mall.content.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 小程序文章列表项
 */
@Data
@Schema(description = "小程序文章列表项")
public class AppArticleVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String title;

    private String author;

    private String cover;

    private String summary;

    /** 浏览量 */
    private Integer views;

    private LocalDateTime publishTime;

    private LocalDateTime createTime;
}
