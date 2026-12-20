package com.bill.portal.mall.marketing.vo;

import com.bill.portal.mall.marketing.entity.MallBargain;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 砍价商品详情（编辑 / 详情回填）：主体字段 + 合并主商品后的规格
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "砍价商品详情")
public class BargainInfoVo extends MarketingSpecVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "砍价商品主体字段")
    private MallBargain bargain;
}
