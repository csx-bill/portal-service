package com.bill.portal.mall.product.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.product.entity.MallProductReply;
import com.bill.portal.mall.product.req.ProductReplyCommentReq;
import com.bill.portal.mall.product.req.ProductReplyPageQuery;
import com.bill.portal.mall.product.req.ProductReplyReq;
import com.bill.portal.mall.product.vo.AppProductReplySummaryVo;
import com.bill.portal.mall.product.vo.ProductReplyVo;

/**
 * 商品评论 Service
 */
public interface IMallProductReplyService extends IService<MallProductReply> {

    /**
     * 评论分页：只统计未删除商品的评论，附商品信息
     */
    IPage<ProductReplyVo> page(Page<MallProductReply> page, ProductReplyPageQuery query);

    /**
     * 小程序商品评论：评价总数、好评率与最新评论
     */
    AppProductReplySummaryVo appList(Long productId, Integer limit);

    /**
     * 添加虚拟评论（后台）
     */
    void virtualCreate(ProductReplyReq req);

    /**
     * 删除评论（逻辑删除）
     */
    void delete(Long id);

    /**
     * 回复评论
     */
    void comment(Long id, ProductReplyCommentReq req);

    /**
     * 商城用户提交订单商品评价
     */
    Long submitByUser(Long userId, com.bill.portal.mall.product.req.AppProductReplySubmitReq req);
}
