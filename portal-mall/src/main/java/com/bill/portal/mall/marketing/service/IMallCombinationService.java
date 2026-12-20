package com.bill.portal.mall.marketing.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.marketing.entity.MallCombination;
import com.bill.portal.mall.marketing.req.CombinationPageQuery;
import com.bill.portal.mall.marketing.req.CombinationSaveReq;
import com.bill.portal.mall.marketing.vo.CombinationInfoVo;

/**
 * 拼团商品 Service
 * <p>
 * is_show 即开关；结束时间必须晚于当前时间；开启中且在活动期内禁止删除。
 */
public interface IMallCombinationService extends IService<MallCombination> {

    /**
     * 拼团商品分页
     */
    IPage<MallCombination> page(Page<MallCombination> page, CombinationPageQuery query);

    /**
     * 拼团商品详情：主体字段 + 合并主商品后的规格
     */
    CombinationInfoVo info(Long id);

    /**
     * 新增拼团商品：单规格时 SKU 只能一条
     */
    Long create(CombinationSaveReq req);

    /**
     * 修改拼团商品
     */
    void update(Long id, CombinationSaveReq req);

    /**
     * 开启 / 关闭（isShow），状态未变化时拒绝
     */
    void updateStatus(Long id, Boolean isShow);

    /**
     * 删除：开启中且在活动期内禁止
     */
    void delete(Long id);
}
