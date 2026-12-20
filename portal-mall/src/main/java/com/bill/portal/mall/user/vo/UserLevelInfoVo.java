package com.bill.portal.mall.user.vo;

import com.bill.portal.mall.user.entity.MallUserLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 我的会员等级信息
 */
@Data
@Schema(description = "我的会员等级信息")
public class UserLevelInfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer growth;

    private String levelName;

    private Integer levelDiscount;

    private String levelBenefits;

    private String nextLevelName;

    private Integer nextLevelGrowth;

    private Integer nextLevelDiscount;

    private List<MallUserLevel> levels = new ArrayList<>();
}
