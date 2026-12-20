package com.bill.portal.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.Jackson3TypeHandler;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品评论
 * <p>
 * 昵称、头像为评论时的快照
 */
@Data
@TableName(value = "mall_product_reply", autoResultMap = true)
@Schema(description = "商品评论")
public class MallProductReply extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "评论ID")
    private Long id;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "评价用户ID")
    private Long userId;

    @Schema(description = "商品分数")
    private Integer productScore;

    @Schema(description = "服务分数")
    private Integer serviceScore;

    @Schema(description = "评论内容")
    private String comment;

    @Schema(description = "评论图片")
    @TableField(typeHandler = Jackson3TypeHandler.class)
    private List<String> pics;

    @Schema(description = "管理员回复内容")
    private String merchantReplyContent;

    @Schema(description = "管理员回复时间")
    private LocalDateTime merchantReplyTime;

    @Schema(description = "是否已回复：false 未回复，true 已回复")
    private Boolean isReply;

    @Schema(description = "用户名称")
    private String nickname;

    @Schema(description = "用户头像")
    private String avatar;

    @Schema(description = "商品规格属性值，多个英文逗号隔开")
    private String sku;

    @Schema(description = "租户ID")
    private Long tenantId;
}
