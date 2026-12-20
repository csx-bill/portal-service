package com.bill.portal.mall.marketing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.Jackson3TypeHandler;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 秒杀时段配置
 * <p>
 * start_time / end_time 存整点小时（0-23）；时段互不重叠。
 */
@Data
@TableName(value = "mall_seckill_time", autoResultMap = true)
@Schema(description = "秒杀时段配置")
public class MallSeckillTime extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "时段ID")
    private Long id;

    @Schema(description = "时段名称")
    private String name;

    @Schema(description = "开始小时（0-23）")
    private Integer startTime;

    @Schema(description = "结束小时（0-23）")
    private Integer endTime;

    @Schema(description = "主图")
    private String img;

    @TableField(typeHandler = Jackson3TypeHandler.class)
    @Schema(description = "轮播图列表")
    private List<String> silderImgs;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：false 关闭，true 开启")
    private Boolean status;

    @Schema(description = "租户ID")
    private Long tenantId;
}
