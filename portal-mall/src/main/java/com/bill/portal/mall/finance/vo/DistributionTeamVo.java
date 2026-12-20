package com.bill.portal.mall.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 分销团队成员（我的下级）
 */
@Data
@Schema(description = "分销团队成员")
public class DistributionTeamVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "脱敏手机号")
    private String phone;

    @Schema(description = "绑定推广关系时间")
    private LocalDateTime spreadTime;

    @Schema(description = "注册时间")
    private LocalDateTime createTime;

    @Schema(description = "消费次数")
    private Integer payCount;

    @Schema(description = "是否推广员")
    private Boolean isPromoter;
}
