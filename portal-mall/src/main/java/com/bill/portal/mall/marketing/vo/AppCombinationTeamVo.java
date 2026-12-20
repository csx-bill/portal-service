package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 小程序拼团团
 */
@Data
@Schema(description = "小程序拼团团")
public class AppCombinationTeamVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long combinationId;

    private Long leaderUserId;

    private String leaderName;

    private String leaderAvatar;

    private Integer people;

    private Integer joinedCount;

    private Integer status;

    private LocalDateTime expireTime;

    private LocalDateTime successTime;

    private Long remainingSeconds;
}