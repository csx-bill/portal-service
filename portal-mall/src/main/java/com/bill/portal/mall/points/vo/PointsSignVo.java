package com.bill.portal.mall.points.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 每日签到信息
 */
@Data
@Schema(description = "每日签到信息")
public class PointsSignVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "是否开启签到")
    private Boolean enabled;

    @Schema(description = "今天是否已签到")
    private Boolean signedToday;

    @Schema(description = "当前连续签到天数")
    private Integer continuousDays;

    @Schema(description = "今日签到奖励积分")
    private Integer todayPoints;

    @Schema(description = "本月已签到日期（yyyy-MM-dd）")
    private List<String> monthSigned = new ArrayList<>();
}
