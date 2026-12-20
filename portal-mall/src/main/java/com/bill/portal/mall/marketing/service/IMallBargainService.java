package com.bill.portal.mall.marketing.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.marketing.entity.MallBargain;
import com.bill.portal.mall.marketing.req.BargainPageQuery;
import com.bill.portal.mall.marketing.req.BargainSaveReq;
import com.bill.portal.mall.marketing.vo.BargainInfoVo;

/**
 * 砍价商品 Service（单规格活动）
 * <p>
 * 须满足 起始金额 - 最低价 ≥ peopleNum × 0.01（每人至少砍 1 分）；
 * 活动进行中（开启且在时间段内）禁止修改与删除。
 */
public interface IMallBargainService extends IService<MallBargain> {

    /**
     * 砍价商品分页
     */
    IPage<MallBargain> page(Page<MallBargain> page, BargainPageQuery query);

    /**
     * 砍价商品详情：主体字段 + 合并主商品后的规格
     */
    BargainInfoVo info(Long id);

    /**
     * 新增砍价商品：单规格
     */
    Long create(BargainSaveReq req);

    /**
     * 修改砍价商品：活动进行中禁止
     */
    void update(Long id, BargainSaveReq req);

    /**
     * 开启 / 关闭：开启前校验关联主商品存在，状态未变化时拒绝
     */
    void updateStatus(Long id, Boolean status);

    /**
     * 删除：活动进行中禁止
     */
    void delete(Long id);
}
