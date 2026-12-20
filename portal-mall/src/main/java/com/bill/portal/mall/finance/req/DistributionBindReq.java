package com.bill.portal.mall.finance.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 绑定推广关系
 */
@Data
@Schema(description = "绑定推广关系")
public class DistributionBindReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "推广人用户ID")
    private Long spreadUid;

    @Schema(description = "邀请码（如 S123456，与 spreadUid 二选一）")
    private String inviteCode;
}
