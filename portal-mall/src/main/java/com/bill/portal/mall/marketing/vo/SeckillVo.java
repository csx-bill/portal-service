package com.bill.portal.mall.marketing.vo;

import com.bill.portal.mall.marketing.entity.MallSeckill;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 秒杀商品列表行视图：实体字段 + 所属时段信息 + 活动状态文案
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "秒杀商品列表行")
public class SeckillVo extends MallSeckill implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "所属时段名称")
    private String managerName;

    @Schema(description = "所属时段文本，如 08:00 - 12:00")
    private String managerTime;

    @Schema(description = "活动状态文案：已关闭 / 未开始 / 进行中 / 已结束")
    private String statusName;
}
