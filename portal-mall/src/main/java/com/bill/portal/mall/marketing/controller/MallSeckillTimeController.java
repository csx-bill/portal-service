package com.bill.portal.mall.marketing.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.marketing.entity.MallSeckillTime;
import com.bill.portal.mall.marketing.req.SeckillTimePageQuery;
import com.bill.portal.mall.marketing.req.SeckillTimeSaveReq;
import com.bill.portal.mall.marketing.service.IMallSeckillTimeService;
import com.bill.portal.mall.marketing.vo.SeckillTimeVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 秒杀时段配置管理端接口
 */
@Tag(name = "商城-秒杀时段")
@Validated
@RestController
@RequestMapping("/mall/marketing/seckill/time")
@AllArgsConstructor
public class MallSeckillTimeController {

    private final IMallSeckillTimeService seckillTimeService;

    @GetMapping("/page")
    @SaCheckPermission("seckillTime:list")
    @Operation(summary = "秒杀时段分页", description = "name 模糊匹配，status 过滤开启 / 关闭，sort、id 升序")
    public R<IPage<SeckillTimeVo>> page(@ParameterObject Page<MallSeckillTime> page,
                                        @ParameterObject SeckillTimePageQuery query) {
        return R.success(seckillTimeService.page(page, query));
    }

    @GetMapping("/{id:\\d+}")
    @SaCheckPermission("seckillTime:list")
    @Operation(summary = "时段详情", description = "time 为 HH:mm,HH:mm 文本")
    public R<SeckillTimeVo> info(@PathVariable("id") Long id) {
        return R.success(seckillTimeService.info(id));
    }

    @PostMapping
    @SaCheckPermission("seckillTime:add")
    @Operation(summary = "新增时段", description = "开始小时须小于结束小时，时段互不重叠")
    public R<String> create(@Valid @RequestBody SeckillTimeSaveReq req) {
        return R.success(String.valueOf(seckillTimeService.create(req)));
    }

    @PutMapping("/{id}")
    @SaCheckPermission("seckillTime:update")
    @Operation(summary = "修改时段", description = "重叠校验排除自身")
    public R<Boolean> update(@PathVariable("id") Long id, @Valid @RequestBody SeckillTimeSaveReq req) {
        seckillTimeService.update(id, req);
        return R.success(true);
    }

    @PutMapping("/{id}/status")
    @SaCheckPermission("seckillTime:status")
    @Operation(summary = "开启 / 关闭时段", description = "状态未变化时拒绝")
    public R<Boolean> updateStatus(@PathVariable("id") Long id,
                                   @RequestParam("status") Boolean status) {
        seckillTimeService.updateStatus(id, status);
        return R.success(true);
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission("seckillTime:delete")
    @Operation(summary = "删除时段", description = "逻辑删除")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        seckillTimeService.delete(id);
        return R.success(true);
    }
}
