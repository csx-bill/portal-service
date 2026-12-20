package com.bill.portal.mall.marketing.vo;

import com.bill.portal.mall.marketing.entity.MallSeckillTime;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 秒杀时段视图：实体字段 + 格式化的 time（"HH:mm,HH:mm"，与参考一致）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "秒杀时段视图")
public class SeckillTimeVo extends MallSeckillTime implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "时段文本，如 08:00,12:00")
    private String time;
}
