package com.bill.portal.mall.marketing.controller;

import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.marketing.service.IMallSeckillService;
import com.bill.portal.mall.marketing.vo.AppSeckillDetailVo;
import com.bill.portal.mall.marketing.vo.AppSeckillVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 小程序秒杀公开接口
 */
@Tag(name = "商城-小程序秒杀")
@RestController
@RequestMapping("/mall/app/public/seckill")
@AllArgsConstructor
public class MallAppSeckillController {

    private final IMallSeckillService seckillService;

    @GetMapping("/list")
    @Operation(summary = "秒杀商品列表", description = "返回当前抢购中与今日即将开始的活动商品")
    public R<List<AppSeckillVo>> list(@RequestParam(value = "limit", required = false) Integer limit) {
        return R.success(seckillService.appList(limit == null ? 10 : limit));
    }

    @GetMapping("/{id:\\d+}")
    @Operation(summary = "秒杀商品详情", description = "含场次、活动 SKU 与活动详情")
    public R<AppSeckillDetailVo> detail(@PathVariable("id") Long id) {
        return R.success(seckillService.appDetail(id));
    }
}