package com.bill.portal.scrm.script.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 话术分组新增/修改请求
 */
@Data
@Schema(description = "话术分组保存请求")
public class WxScriptGroupSaveReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "分组ID（修改时必传）")
    private Long id;

    @Schema(description = "企业ID")
    @NotBlank
    private String corpId;

    @Schema(description = "分组名称")
    @NotBlank
    @Size(max = 60, message = "分组名称不能超过60个字符")
    private String groupName;

    @Schema(description = "排序值，升序（小的在前）")
    private Long sort;
}
