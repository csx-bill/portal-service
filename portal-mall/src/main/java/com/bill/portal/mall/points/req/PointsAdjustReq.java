package com.bill.portal.mall.points.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 后台调整积分
 */
@Data
public class PointsAdjustReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请填写调整积分")
    private Integer change;

    private String remark;
}