package com.bill.portal.scrm.script.req;

import com.bill.portal.scrm.script.dto.ScriptContentItem;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 话术新增/修改请求
 */
@Data
@Schema(description = "话术保存请求")
public class WxScriptSaveReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "话术ID（修改时必传）")
    private Long id;

    @Schema(description = "企业ID")
    @NotBlank
    private String corpId;

    @Schema(description = "所属分组ID")
    @NotNull
    private Long groupId;

    @Schema(description = "话术标题")
    @NotBlank
    @Size(max = 100, message = "标题不能超过100个字符")
    private String title;

    @Schema(description = "多段混合内容（text/image/video/link）")
    @NotEmpty
    @Valid
    private List<ScriptContentItem> content;

    @Schema(description = "排序值，升序（小的在前）")
    private Long sort;
}
