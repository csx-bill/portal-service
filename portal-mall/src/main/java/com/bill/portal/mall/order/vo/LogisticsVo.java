package com.bill.portal.mall.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 物流轨迹
 */
@Data
@Schema(description = "物流轨迹")
public class LogisticsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String company;

    private String deliveryName;

    private String deliveryId;

    @Schema(description = "物流状态：0 在途，1 揽收，2 疑难，3 已签收，4 退签，5 派件，6 退回")
    private String state;

    @Schema(description = "状态文案")
    private String stateText;

    private List<Trace> traces = new ArrayList<>();

    @Data
    @Schema(description = "物流轨迹节点")
    public static class Trace implements Serializable {

        private static final long serialVersionUID = 1L;

        private String time;

        private String context;
    }
}
