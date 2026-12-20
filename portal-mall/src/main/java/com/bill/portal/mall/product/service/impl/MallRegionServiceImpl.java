package com.bill.portal.mall.product.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.mall.product.entity.MallRegion;
import com.bill.portal.mall.product.mapper.MallRegionMapper;
import com.bill.portal.mall.product.service.IMallRegionService;
import com.bill.portal.mall.product.vo.RegionTreeVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 省市区字典 Service 实现
 */
@Service
public class MallRegionServiceImpl extends ServiceImpl<MallRegionMapper, MallRegion> implements IMallRegionService {

    @Override
    public List<RegionTreeVo> tree() {
        List<MallRegion> all = super.list(Wrappers.<MallRegion>lambdaQuery()
                .select(MallRegion::getCityId, MallRegion::getParentId, MallRegion::getName));
        // 节点按 cityId 索引，父子关系用 parentId（= 父级的 cityId）挂接
        Map<Integer, RegionTreeVo> nodeMap = new HashMap<>();
        for (MallRegion region : all) {
            RegionTreeVo node = new RegionTreeVo();
            node.setCityId(region.getCityId());
            node.setName(region.getName());
            node.setChild(new ArrayList<>());
            nodeMap.put(region.getCityId(), node);
        }
        List<RegionTreeVo> roots = new ArrayList<>();
        for (MallRegion region : all) {
            RegionTreeVo node = nodeMap.get(region.getCityId());
            RegionTreeVo parent = region.getParentId() == null ? null : nodeMap.get(region.getParentId());
            if (parent != null && parent != node) {
                parent.getChild().add(node);
            } else {
                roots.add(node);
            }
        }
        return roots;
    }
}
