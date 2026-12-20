package com.bill.portal.mall.points.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 积分流水
 */
@Data
public class PointsLogVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Integer changeValue;

    private Integer balance;

    private String type;

    private Long orderId;

    private LocalDateTime expireTime;

    private String remark;

    private LocalDateTime createTime;
}