package com.bill.portal.mall.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 佣金记录行
 */
@Data
@Schema(description = "佣金记录行")
public class BrokerageRecordVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "流水ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "变动类型：1 增加，2 扣减")
    private Integer type;

    @Schema(description = "变动金额")
    private BigDecimal price;

    @Schema(description = "变动类型文案")
    private String title;

    @Schema(description = "变动信息")
    private String mark;

    @Schema(description = "流水状态")
    private Integer status;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}