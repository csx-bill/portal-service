package com.bill.portal.mall.content.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文章保存
 */
@Data
@Schema(description = "文章保存")
public class ArticleSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题最长200字")
    private String title;

    @Size(max = 64, message = "作者最长64字")
    private String author;

    @Size(max = 500, message = "封面地址过长")
    private String cover;

    @Size(max = 500, message = "摘要最长500字")
    private String summary;

    @Schema(description = "正文（富文本）")
    private String content;

    @Schema(description = "状态：true 发布，false 草稿")
    private Boolean status;

    private Integer sort;

    private LocalDateTime publishTime;
}
