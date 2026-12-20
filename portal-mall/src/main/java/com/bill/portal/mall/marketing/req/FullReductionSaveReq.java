package com.bill.portal.mall.marketing.req;

import com.bill.portal.mall.marketing.dto.FullReductionRule;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 满减活动保存
 */
@Data
@Schema(description = "满减活动保存")
public class FullReductionSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "活动名称不能为空")
    @Size(max = 100, message = "活动名称最长100字")
    private String name;

    private Integer scopeType;

    @Size(max = 1000, message = "范围ID过长")
    private String scopeIds;

    @Valid
    @NotEmpty(message = "请至少配置一条阶梯规则")
    private List<FullReductionRule> rules;

    @Schema(description = "开始时间 yyyy-MM-dd HH:mm:ss")
    private String startTime;

    @Schema(description = "结束时间 yyyy-MM-dd HH:mm:ss")
    private String endTime;

    private Boolean status;

    private Integer sort;
}
