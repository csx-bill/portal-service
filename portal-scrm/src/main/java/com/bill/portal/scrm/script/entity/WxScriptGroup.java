package com.bill.portal.scrm.script.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 话术分组
 */
@Data
@TableName("wx_script_group")
@Schema(description = "话术分组")
public class WxScriptGroup extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "企业ID")
    private String corpId;

    @Schema(description = "分组名称")
    private String groupName;

    @Schema(description = "排序值，升序（小的在前）")
    private Long sort;

    @Schema(description = "租户ID")
    private Long tenantId;
}
