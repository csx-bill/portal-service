package com.bill.portal.mall.marketing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bill.portal.common.core.model.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 砍价帮砍记录
 */
@Data
@TableName("mall_bargain_help")
@Schema(description = "砍价帮砍记录")
public class MallBargainHelp extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long bargainUserId;

    private Long bargainId;

    private Long helperUserId;

    private BigDecimal cutPrice;

    private Long tenantId;
}