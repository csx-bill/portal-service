package com.bill.portal.mall.marketing.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 秒杀时段保存
 * <p>
 * time 格式 "HH:mm,HH:mm"（如 08:00,12:00），按开始小时解析存储；时段互不重叠。
 */
@Data
@Schema(description = "秒杀时段保存")
public class SeckillTimeSaveReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请填写时段名称")
    @Schema(description = "时段名称")
    private String name;

    @NotBlank(message = "请选择秒杀时段")
    @Schema(description = "秒杀时段，格式 HH:mm,HH:mm")
    private String time;

    @Schema(description = "主图")
    private String img;

    @Schema(description = "轮播图列表")
    private List<String> silderImgs;

    @NotNull(message = "排序不能为空")
    @Min(value = 0, message = "排序不能小于0")
    @Schema(description = "排序")
    private Integer sort;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态：false 关闭，true 开启")
    private Boolean status;
}
