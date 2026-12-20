package com.bill.portal.mall.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户分组（mall_user.group_id 逗号引用）
 */
@Data
@TableName(value = "mall_user_group")
@Schema(description = "用户分组")
public class MallUserGroup extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "分组ID")
    private Long id;

    @Schema(description = "分组名称")
    private String groupName;

    @Schema(description = "租户ID")
    private Long tenantId;
}
