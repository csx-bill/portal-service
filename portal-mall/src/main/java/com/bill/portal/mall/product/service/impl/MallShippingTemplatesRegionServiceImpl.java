package com.bill.portal.mall.product.service.impl;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.product.dto.FreightRegionItem;
import com.bill.portal.mall.product.entity.MallShippingTemplatesRegion;
import com.bill.portal.mall.product.mapper.MallShippingTemplatesRegionMapper;
import com.bill.portal.mall.product.service.IMallShippingTemplatesRegionService;
import com.bill.portal.mall.product.util.FreightTitleUtil;
import com.bill.portal.mall.product.vo.FreightRegionGroupVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 运费模板指定区域费用 Service 实现
 */
@Service
public class MallShippingTemplatesRegionServiceImpl
        extends ServiceImpl<MallShippingTemplatesRegionMapper, MallShippingTemplatesRegion>
        implements IMallShippingTemplatesRegionService {

    @Override
    public boolean saveAll(List<FreightRegionItem> items, Long tempId) {
        List<MallShippingTemplatesRegion> rows = new ArrayList<>();
        for (FreightRegionItem item : items) {
            // 分组唯一值：同一行区域数据（同城市列表、同首件续件费用）
            String uniqid = SecureUtil.md5(item.toString());
            List<List<Integer>> paths = FreightTitleUtil.parsePaths(item.getTitle());
            if (FreightTitleUtil.isAll(item.getCityId())) {
                if (paths.isEmpty()) {
                    throw new CheckedException("请选择城市");
                }
                rows.add(buildRow(tempId, 0, JSONUtil.toJsonStr(paths.get(0)), item, uniqid));
            } else {
                Map<Integer, String> cityMap = FreightTitleUtil.cityTitleMap(paths);
                for (Integer cityId : FreightTitleUtil.parseCityIds(item.getCityId())) {
                    rows.add(buildRow(tempId, cityId, cityMap.get(cityId), item, uniqid));
                }
            }
        }
        if (rows.isEmpty()) {
            return true;
        }
        return super.saveBatch(rows);
    }

    @Override
    public boolean deleteByTempId(Long tempId) {
        return super.remove(Wrappers.<MallShippingTemplatesRegion>lambdaQuery()
                .eq(MallShippingTemplatesRegion::getTempId, tempId));
    }

    @Override
    public List<FreightRegionGroupVo> listGroup(Long tempId) {
        List<MallShippingTemplatesRegion> list = super.list(Wrappers.<MallShippingTemplatesRegion>lambdaQuery()
                .select(MallShippingTemplatesRegion::getTitle, MallShippingTemplatesRegion::getFirst,
                        MallShippingTemplatesRegion::getFirstPrice, MallShippingTemplatesRegion::getRenewal,
                        MallShippingTemplatesRegion::getRenewalPrice, MallShippingTemplatesRegion::getUniqid)
                .eq(MallShippingTemplatesRegion::getTempId, tempId));
        List<FreightRegionGroupVo> result = new ArrayList<>();
        if (list == null || list.isEmpty()) {
            return result;
        }
        // 按 uniqid 分组，保持落库顺序
        Map<String, List<MallShippingTemplatesRegion>> grouped = list.stream()
                .collect(Collectors.groupingBy(MallShippingTemplatesRegion::getUniqid, LinkedHashMap::new,
                        Collectors.toList()));
        for (Map.Entry<String, List<MallShippingTemplatesRegion>> entry : grouped.entrySet()) {
            String title = entry.getValue().stream()
                    .map(MallShippingTemplatesRegion::getTitle)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining(","));
            MallShippingTemplatesRegion region = entry.getValue().get(0);
            FreightRegionGroupVo vo = new FreightRegionGroupVo();
            vo.setTitle(title);
            vo.setFirst(region.getFirst());
            vo.setFirstPrice(region.getFirstPrice());
            vo.setRenewal(region.getRenewal());
            vo.setRenewalPrice(region.getRenewalPrice());
            result.add(vo);
        }
        return result;
    }

    private MallShippingTemplatesRegion buildRow(Long tempId, Integer cityId, String title, FreightRegionItem item,
                                                 String uniqid) {
        MallShippingTemplatesRegion row = new MallShippingTemplatesRegion();
        row.setTempId(tempId);
        row.setCityId(cityId);
        row.setTitle(title);
        row.setUniqid(uniqid);
        row.setFirst(item.getFirst());
        row.setFirstPrice(item.getFirstPrice());
        row.setRenewal(item.getRenewal());
        row.setRenewalPrice(item.getRenewalPrice());
        return row;
    }
}
