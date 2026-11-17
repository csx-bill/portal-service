package com.bill.portal.scrm.corp.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 应用管理员列表项VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "应用管理员信息")
public class WxAppAdminVO {

    @Schema(description = "管理员userid")
    private String userId;

    @Schema(description = "管理员open_userid（服务商视角的唯一标识）")
    private String openUserId;

    @Schema(description = "管理员身份：1-超级管理员，2-二级管理员")
    private Integer authType;
}
