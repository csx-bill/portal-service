package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 砍价发起记录
 */
@Data
@Schema(description = "砍价发起记录")
public class AppBargainRecordVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long userId;

    private Long bargainId;

    private String title;

    private String image;

    private BigDecimal startPrice;

    private BigDecimal currentPrice;

    private BigDecimal minPrice;

    private Integer peopleNum;

    private Integer helpCount;

    private Integer status;

    private String state;

    private Long orderId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private List<Helper> helpers;

    @Data
    @Schema(description = "帮砍好友")
    public static class Helper implements Serializable {

        private static final long serialVersionUID = 1L;

        private Long userId;

        private String nickname;

        private BigDecimal cutPrice;

        private LocalDateTime createTime;
    }
}