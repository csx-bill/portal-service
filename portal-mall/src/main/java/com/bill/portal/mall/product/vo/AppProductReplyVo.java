package com.bill.portal.mall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 小程序商品评论
 */
@Data
@Schema(description = "小程序商品评论")
public class AppProductReplyVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "评论ID")
    private Long id;

    @Schema(description = "商品分数")
    private Integer productScore;

    @Schema(description = "评论内容")
    private String comment;

    @Schema(description = "评论图片")
    private List<String> pics;

    @Schema(description = "用户名称")
    private String nickname;

    @Schema(description = "用户头像")
    private String avatar;

    @Schema(description = "商品规格")
    private String sku;

    @Schema(description = "评论时间")
    private LocalDateTime createTime;

    @Schema(description = "商家回复")
    private String merchantReplyContent;
}
