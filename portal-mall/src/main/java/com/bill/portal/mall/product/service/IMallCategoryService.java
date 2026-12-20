package com.bill.portal.mall.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.product.entity.MallCategory;
import com.bill.portal.mall.product.req.CategorySaveReq;
import com.bill.portal.mall.product.vo.CategoryTreeVo;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 商品分类 Service
 */
public interface IMallCategoryService extends IService<MallCategory> {

    /**
     * 分类树：status 为 -1 或空表示全部；按名称搜索时把命中节点的父级一并带出
     */
    List<CategoryTreeVo> tree(Integer status, String name);

    /**
     * 新增分类，同级同名校验，返回分类ID
     */
    Long create(CategorySaveReq req);

    /**
     * 修改分类：重算 path；禁用时连同全部下级一起禁用，启用时把全部上级一并启用
     */
    void update(Long id, CategorySaveReq req);

    /**
     * 删除分类，存在下级时拒绝
     */
    void delete(Long id);

    /**
     * 切换分类状态（启用 / 失效）
     */
    void updateStatus(Long id);

    /**
     * id 到分类名称的映射
     */
    Map<Long, String> nameMap(Collection<Long> ids);
}
