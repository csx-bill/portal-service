package com.bill.portal.scrm.script.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.Jackson3TypeHandler;
import com.bill.portal.common.core.model.BaseEntity;
import com.bill.portal.scrm.script.dto.ScriptContentItem;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 话术条目（content 为多段混合内容 JSON：文本/图片/视频/链接，字段与欢迎语/群发同构）
 */
@Data
@TableName(value = "wx_script", autoResultMap = true)
@Schema(description = "话术条目")
public class WxScript extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "企业ID")
    private String corpId;

    @Schema(description = "所属分组ID（wx_script_group.id）")
    private Long groupId;

    @Schema(description = "话术标题")
    private String title;

    @Schema(description = "多段混合内容JSON（text/image/video/link）")
    @TableField(typeHandler = Jackson3TypeHandler.class)
    private List<ScriptContentItem> content;

    @Schema(description = "排序值，升序（小的在前）")
    private Long sort;

    @Schema(description = "租户ID")
    private Long tenantId;
}
