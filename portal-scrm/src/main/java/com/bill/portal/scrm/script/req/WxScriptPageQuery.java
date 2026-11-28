package com.bill.portal.scrm.script.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 话术分页查询
 */
@Data
@Schema(description = "话术分页查询")
public class WxScriptPageQuery implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "企业ID")
    @NotBlank
    private String corpId;

    @Schema(description = "分组ID（不传查全部分组）")
    private Long groupId;

    @Schema(description = "关键词（匹配标题/文本内容）")
    private String keyword;
}
