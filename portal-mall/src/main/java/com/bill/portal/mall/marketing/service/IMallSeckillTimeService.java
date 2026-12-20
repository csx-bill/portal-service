package com.bill.portal.mall.marketing.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.marketing.entity.MallSeckillTime;
import com.bill.portal.mall.marketing.req.SeckillTimePageQuery;
import com.bill.portal.mall.marketing.req.SeckillTimeSaveReq;
import com.bill.portal.mall.marketing.vo.SeckillTimeVo;

/**
 * 秒杀时段配置 Service
 */
public interface IMallSeckillTimeService extends IService<MallSeckillTime> {

    /**
     * 分页列表，sort、id 升序
     */
    IPage<SeckillTimeVo> page(Page<MallSeckillTime> page, SeckillTimePageQuery query);

    /**
     * 详情，time 为 "HH:mm,HH:mm" 文本
     */
    SeckillTimeVo info(Long id);

    /**
     * 新增时段，开始小时必须小于结束小时且不与已有时段重叠
     */
    Long create(SeckillTimeSaveReq req);

    /**
     * 修改时段（重叠校验排除自身）
     */
    void update(Long id, SeckillTimeSaveReq req);

    /**
     * 开启 / 关闭，状态未变化时拒绝
     */
    void updateStatus(Long id, Boolean status);

    /**
     * 删除（逻辑删除）
     */
    void delete(Long id);
}
