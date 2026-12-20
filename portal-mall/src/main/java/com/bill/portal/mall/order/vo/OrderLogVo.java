package com.bill.portal.mall.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单操作记录
 */
@Data
@Schema(description = "订单操作记录")
public class OrderLogVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "操作类型")
    private String changeType;

    @Schema(description = "操作记录")
    private String changeMessage;

    @Schema(description = "操作时间")
    private LocalDateTime createTime;
}