package com.bill.portal.mall.user.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 编辑商城用户（参考编辑表单：地址 / 备注 / 分组 / 标签 / 推广员 / 状态）
 */
@Data
@Schema(description = "编辑商城用户")
public class UserUpdateReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "详细地址")
    private String addres;

    @Schema(description = "用户备注")
    private String mark;

    @Schema(description = "用户分组 id，多个逗号分隔（空串清空）")
    private String groupId;

    @Schema(description = "标签 id，多个逗号分隔（空串清空）")
    private String tagId;

    @NotNull(message = "请选择是否为推广员")
    @Schema(description = "是否为推广员")
    private Boolean isPromoter;

    @NotNull(message = "请选择状态")
    @Schema(description = "状态：true 正常，false 禁止")
    private Boolean status;
}
