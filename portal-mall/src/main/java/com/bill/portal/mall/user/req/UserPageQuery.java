package com.bill.portal.mall.user.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商城用户列表查询
 */
@Data
@Schema(description = "商城用户列表查询")
public class UserPageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "搜索类型：all 全部，uid 用户ID，phone 手机号，nickname 用户昵称")
    private String searchType;

    @Schema(description = "搜索关键字（配合 searchType）")
    private String content;

    @Schema(description = "用户分组 id，多个逗号分隔")
    private String groupId;

    @Schema(description = "标签 id，多个逗号分隔")
    private String tagId;

    @Schema(description = "用户类型（注册来源，如 mall-mini）")
    private String userType;

    @Schema(description = "状态：false 禁止，true 正常")
    private Boolean status;

    @Schema(description = "是否为推广员")
    private Boolean isPromoter;

    @Schema(description = "消费次数筛选：0 无消费，1-5 为至少 N 次")
    private Integer payCount;

    @Schema(description = "性别：0 未知，1 男，2 女，3 保密")
    private Integer sex;

    @Schema(description = "创建日期范围，格式 YYYY-MM-DD,YYYY-MM-DD")
    private String dateLimit;
}
