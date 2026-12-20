package com.bill.portal.mall.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 小程序砍价详情
 */
@Data
@Schema(description = "小程序砍价详情")
public class AppBargainDetailVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private AppBargainVo bargain;

    private AppBargainSkuVo sku;

    private String content;

    private AppBargainRecordVo record;

    private List<AppBargainRecordVo> records;
}