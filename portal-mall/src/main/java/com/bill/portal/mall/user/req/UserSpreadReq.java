package com.bill.portal.mall.user.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 修改上级推广人（目标用户 id）；清除上级走 DELETE /{id}/spread
 */
@Data
@Schema(description = "修改上级推广人")
public class UserSpreadReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请选择新的上级推广人")
    @Schema(description = "新的上级推广人用户ID")
    private Long spreadUid;
}
