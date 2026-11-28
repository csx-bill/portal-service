package com.bill.portal.scrm.script.vo;

import com.bill.portal.scrm.script.dto.ScriptContentItem;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 话术列表/详情项（content 已反序列化为多段内容）
 */
@Data
@Schema(description = "话术项")
public class WxScriptVo implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "话术ID")
    private String id;

    @Schema(description = "所属分组ID")
    private String groupId;

    @Schema(description = "分组名称")
    private String groupName;

    @Schema(description = "话术标题")
    private String title;

    @Schema(description = "多段混合内容（text/image/video/link）")
    private List<ScriptContentItem> content;

    @Schema(description = "排序值")
    private Long sort;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
