package com.bill.portal.mall.marketing.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.marketing.entity.MallSeckill;
import com.bill.portal.mall.marketing.req.SeckillPageQuery;
import com.bill.portal.mall.marketing.req.SeckillSaveReq;
import com.bill.portal.mall.marketing.service.IMallSeckillService;
import com.bill.portal.mall.marketing.vo.SeckillInfoVo;
import com.bill.portal.mall.marketing.vo.SeckillVo;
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
 * 秒杀商品管理端接口
 */
@Tag(name = "商城-秒杀商品")
@Validated
@RestController
@RequestMapping("/mall/marketing/seckill")
@AllArgsConstructor
public class MallSeckillController {

    private final IMallSeckillService seckillService;

    @GetMapping("/page")
    @SaCheckPermission("seckill:list")
    @Operation(summary = "秒杀商品分页", description = "keywords 匹配标题，timeId / status 过滤；行内附时段信息与状态文案")
    public R<IPage<SeckillVo>> page(@ParameterObject Page<MallSeckill> page,
                                    @ParameterObject SeckillPageQuery query) {
        return R.success(seckillService.page(page, query));
    }

    @GetMapping("/{id:\\d+}")
    @SaCheckPermission("seckill:list")
    @Operation(summary = "秒杀商品详情", description = "主体字段 + 按 suk 合并主商品后的规格，供编辑 / 详情回填")
    public R<SeckillInfoVo> info(@PathVariable("id") Long id) {
        return R.success(seckillService.info(id));
    }

    @PostMapping
    @SaCheckPermission("seckill:add")
    @Operation(summary = "新增秒杀商品", description = "标题未删除记录中唯一；每条 SKU 限量不大于库存")
    public R<String> create(@Valid @RequestBody SeckillSaveReq req) {
        return R.success(String.valueOf(seckillService.create(req)));
    }

    @PutMapping("/{id}")
    @SaCheckPermission("seckill:update")
    @Operation(summary = "修改秒杀商品", description = "开启中禁止修改")
    public R<Boolean> update(@PathVariable("id") Long id, @Valid @RequestBody SeckillSaveReq req) {
        seckillService.update(id, req);
        return R.success(true);
    }

    @PutMapping("/{id}/status")
    @SaCheckPermission("seckill:status")
    @Operation(summary = "开启 / 关闭秒杀", description = "开启前校验关联主商品存在；状态未变化时拒绝")
    public R<Boolean> updateStatus(@PathVariable("id") Long id,
                                   @RequestParam("status") Integer status) {
        seckillService.updateStatus(id, status);
        return R.success(true);
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission("seckill:delete")
    @Operation(summary = "删除秒杀商品", description = "开启中禁止删除")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        seckillService.delete(id);
        return R.success(true);
    }
}
