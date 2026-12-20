package com.bill.portal.mall.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 推广海报 / 分享信息
 */
@Data
@Schema(description = "推广海报 / 分享信息")
public class DistributionPosterVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "推广人用户ID")
    private Long userId;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "邀请码")
    private String inviteCode;

    @Schema(description = "分享标题")
    private String shareTitle;

    @Schema(description = "小程序分享路径")
    private String sharePath;

    @Schema(description = "海报副标题")
    private String posterTip;

    @Schema(description = "团队人数")
    private Long teamCount;

    @Schema(description = "可提现佣金")
    private BigDecimal brokeragePrice;

    @Schema(description = "分销功能是否开启")
    private Boolean brokerageEnabled;

    @Schema(description = "推广二维码图片 Data URL")
    private String qrcode;

    @Schema(description = "二维码内容")
    private String qrcodeContent;
}
