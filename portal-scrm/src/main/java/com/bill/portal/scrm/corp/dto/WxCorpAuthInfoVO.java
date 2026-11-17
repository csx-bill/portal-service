package com.bill.portal.scrm.corp.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 获取企业授权信息 响应VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "企业授权信息")
public class WxCorpAuthInfoVO {

    @Schema(description = "授权企业ID")
    private String corpId;

    @Schema(description = "授权企业名称")
    private String corpName;

    @Schema(description = "代开发应用agentId")
    private Integer agentId;

    @Schema(description = "代开发应用名称")
    private String agentName;

    @Schema(description = "代开发应用方形头像")
    private String squareLogoUrl;

    @Schema(description = "版本名称")
    private String editionName;

    @Schema(description = "应用状态：1-已启用，0-未启用")
    private Integer appStatus;

    @Schema(description = "可用成员数量上限")
    private Long userLimit;

    @Schema(description = "版本到期时间（秒级时间戳），永久授权为0")
    private Long expiredTime;

    @Schema(description = "是否代开发应用")
    private Boolean isCustomizedApp;
}
