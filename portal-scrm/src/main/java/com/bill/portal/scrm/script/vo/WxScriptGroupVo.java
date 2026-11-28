package com.bill.portal.scrm.script.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 话术分组列表项（含话术数量）
 */
@Data
@Schema(description = "话术分组列表项")
public class WxScriptGroupVo implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "分组ID")
    private String id;

    @Schema(description = "分组名称")
    private String groupName;

    @Schema(description = "排序值")
    private Long sort;

    @Schema(description = "组内话术数量")
    private Long scriptCount;
}
