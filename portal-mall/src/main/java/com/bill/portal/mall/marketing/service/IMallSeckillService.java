package com.bill.portal.mall.marketing.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.marketing.entity.MallSeckill;
import com.bill.portal.mall.marketing.req.SeckillPageQuery;
import com.bill.portal.mall.marketing.req.SeckillSaveReq;
import com.bill.portal.mall.marketing.vo.AppSeckillDetailVo;
import com.bill.portal.mall.marketing.vo.AppSeckillVo;
import com.bill.portal.mall.marketing.vo.SeckillInfoVo;
import com.bill.portal.mall.marketing.vo.SeckillVo;

import java.util.List;

/**
 * 秒杀商品 Service
 * <p>
 * 规格整体提交并按 suk 回连主商品；开启中禁止修改与删除。
 */
public interface IMallSeckillService extends IService<MallSeckill> {

    /**
     * 秒杀商品分页，行内附时段信息与状态文案（已关闭 / 未开始 / 进行中 / 已结束）
     */
    IPage<SeckillVo> page(Page<MallSeckill> page, SeckillPageQuery query);

    /**
     * 秒杀商品详情：主体字段 + 合并主商品后的规格
     */
    SeckillInfoVo info(Long id);

    /**
     * 新增秒杀商品：标题在未删除记录中唯一；每条 SKU 限量不大于库存
     */
    Long create(SeckillSaveReq req);

    /**
     * 修改秒杀商品：开启中禁止
     */
    void update(Long id, SeckillSaveReq req);

    /**
     * 开启 / 关闭：开启前校验关联主商品存在，状态未变化时拒绝
     */
    void updateStatus(Long id, Integer status);

    /**
     * 删除：开启中禁止
     */
    void delete(Long id);

    /**
     * 小程序秒杀列表：当前抢购中与今日即将开始
     */
    List<AppSeckillVo> appList(int limit);

    /**
     * 小程序秒杀详情
     */
    AppSeckillDetailVo appDetail(Long id);

    /**
     * 下单扣减秒杀活动库存 / 限量 / 增加销量
     */
    void deductStock(Long seckillId, Long seckillSkuId, int num);

    /**
     * 取消 / 退款返还秒杀活动库存 / 限量 / 减少销量
     */
    void returnStock(Long seckillId, Long seckillSkuId, int num);
}
