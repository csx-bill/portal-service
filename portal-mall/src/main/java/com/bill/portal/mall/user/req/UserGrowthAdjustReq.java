package com.bill.portal.mall.user.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 后台调整用户成长值
 */
@Data
@Schema(description = "后台调整用户成长值")
public class UserGrowthAdjustReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "调整成长值不能为空")
    private Integer change;

    @Size(max = 255, message = "备注最长255字")
    private String remark;
}
