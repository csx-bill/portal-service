package com.bill.portal.mall.product.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.product.entity.MallCategory;
import com.bill.portal.mall.product.mapper.MallCategoryMapper;
import com.bill.portal.mall.product.req.CategorySaveReq;
import com.bill.portal.mall.product.service.IMallCategoryService;
import com.bill.portal.mall.product.vo.CategoryTreeVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 商品分类 Service 实现
 * <p>
 * path 形如 /0/1/5/：一级分类为 /0/，下级为「父级 path + 父级 id + /」
 */
@Service
@RequiredArgsConstructor
public class MallCategoryServiceImpl extends ServiceImpl<MallCategoryMapper, MallCategory> implements IMallCategoryService {

    @Override
    public List<CategoryTreeVo> tree(Integer status, String name) {
        List<MallCategory> all = new ArrayList<>(super.list(Wrappers.<MallCategory>lambdaQuery()
                .eq(status != null && status >= 0, MallCategory::getStatus, status)
                .like(StringUtils.hasText(name), MallCategory::getName, name)
                .orderByDesc(MallCategory::getSort)
                .orderByAsc(MallCategory::getId)));
        if (CollUtil.isEmpty(all)) {
            return new ArrayList<>();
        }
        // 按名称搜索时，把命中节点的父级一并带出，保证树连通
        if (StringUtils.hasText(name)) {
            Set<Long> ids = all.stream().map(MallCategory::getId).collect(Collectors.toSet());
            List<Long> pids = all.stream()
                    .map(MallCategory::getPid)
                    .filter(pid -> pid != null && pid > 0 && !ids.contains(pid))
                    .distinct()
                    .toList();
            if (!pids.isEmpty()) {
                all.addAll(super.listByIds(pids));
            }
        }
        Map<Long, CategoryTreeVo> nodeMap = new HashMap<>();
        for (MallCategory category : all) {
            CategoryTreeVo node = new CategoryTreeVo();
            BeanUtil.copyProperties(category, node);
            node.setChild(new ArrayList<>());
            nodeMap.put(category.getId(), node);
        }
        List<CategoryTreeVo> roots = new ArrayList<>();
        for (CategoryTreeVo node : nodeMap.values()) {
            CategoryTreeVo parent = node.getPid() == null ? null : nodeMap.get(node.getPid());
            if (parent != null && parent != node) {
                parent.getChild().add(node);
            } else {
                roots.add(node);
            }
        }
        return roots;
    }

    @Override
    public Long create(CategorySaveReq req) {
        String path = getPathByPid(req.getPid());
        if (existsName(req.getName(), path)) {
            throw new CheckedException("此分类已存在");
        }
        MallCategory category = new MallCategory();
        BeanUtil.copyProperties(req, category);
        category.setPath(path);
        category.setIcon(normalizeIcon(req.getIcon()));
        super.save(category);
        return category.getId();
    }

    @Override
    public void update(Long id, CategorySaveReq req) {
        MallCategory category = new MallCategory();
        BeanUtil.copyProperties(req, category);
        category.setId(id);
        category.setPath(getPathByPid(req.getPid()));
        category.setIcon(normalizeIcon(req.getIcon()));
        super.updateById(category);
        if (!Boolean.TRUE.equals(req.getStatus())) {
            // 禁用：连同全部下级一起失效
            super.update(Wrappers.<MallCategory>lambdaUpdate()
                    .set(MallCategory::getStatus, false)
                    .like(MallCategory::getPath, "/" + id + "/"));
        } else {
            // 启用：把 path 上的全部上级一并启用
            MallCategory current = super.getById(id);
            if (current != null && StringUtils.hasText(current.getPath())) {
                List<Long> ancestorIds = Arrays.stream(current.getPath().split("/"))
                        .filter(StringUtils::hasText)
                        .map(Long::valueOf)
                        .filter(pid -> pid != 0)
                        .toList();
                if (!ancestorIds.isEmpty()) {
                    super.update(Wrappers.<MallCategory>lambdaUpdate()
                            .set(MallCategory::getStatus, true)
                            .in(MallCategory::getId, ancestorIds));
                }
            }
        }
    }

    @Override
    public void delete(Long id) {
        if (super.count(Wrappers.<MallCategory>lambdaQuery().like(MallCategory::getPath, "/" + id + "/")) > 0) {
            throw new CheckedException("当前分类下有子类，请先删除子类！");
        }
        super.removeById(id);
    }

    @Override
    public void updateStatus(Long id) {
        MallCategory category = super.getById(id);
        if (category == null) {
            throw new CheckedException("分类不存在");
        }
        super.update(Wrappers.<MallCategory>lambdaUpdate()
                .set(MallCategory::getStatus, !Boolean.TRUE.equals(category.getStatus()))
                .eq(MallCategory::getId, id));
    }

    @Override
    public Map<Long, String> nameMap(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return new HashMap<>();
        }
        return super.listByIds(new ArrayList<>(new LinkedHashSet<>(ids))).stream()
                .collect(Collectors.toMap(MallCategory::getId, MallCategory::getName, (a, b) -> a));
    }

    private boolean existsName(String name, String path) {
        return super.count(Wrappers.<MallCategory>lambdaQuery()
                .eq(MallCategory::getName, name)
                .eq(MallCategory::getPath, path)) > 0;
    }

    /**
     * 图标地址：未传或空白时存空串，保证修改时能把图标清空
     */
    private String normalizeIcon(String icon) {
        return StringUtils.hasText(icon) ? icon : "";
    }

    /**
     * 父级 path + 父级 id + /；父级不存在（一级分类）时为 /0/
     */
    private String getPathByPid(Long pid) {
        if (pid == null || pid == 0) {
            return "/0/";
        }
        MallCategory parent = super.getById(pid);
        if (parent == null) {
            throw new CheckedException("父级分类不存在");
        }
        return parent.getPath() + pid + "/";
    }
}
