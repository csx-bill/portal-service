package com.bill.portal.mall.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商城用户列表/详情视图：实体字段 + 联表展示（分组名 / 标签名 / 上级昵称），不含密码与账号
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "商城用户视图")
public class UserVo extends com.bill.portal.mall.user.entity.MallUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "分组名称（逗号拼接）")
    private String groupName;

    @Schema(description = "标签名称（逗号拼接）")
    private String tagName;

    @Schema(description = "上级推广人昵称，无上级时为「无」")
    private String spreadNickname;

    @Schema(description = "当前会员等级名称")
    private String levelName;

    @Schema(description = "当前会员等级折扣（100 表示无折扣）")
    private Integer levelDiscount;
}
