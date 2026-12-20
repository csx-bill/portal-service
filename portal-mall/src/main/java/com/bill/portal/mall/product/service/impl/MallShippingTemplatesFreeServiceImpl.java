package com.bill.portal.mall.product.service.impl;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.product.dto.FreightFreeItem;
import com.bill.portal.mall.product.entity.MallShippingTemplatesFree;
import com.bill.portal.mall.product.mapper.MallShippingTemplatesFreeMapper;
import com.bill.portal.mall.product.service.IMallShippingTemplatesFreeService;
import com.bill.portal.mall.product.util.FreightTitleUtil;
import com.bill.portal.mall.product.vo.FreightFreeGroupVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 运费模板包邮规则 Service 实现
 */
@Service
public class MallShippingTemplatesFreeServiceImpl
        extends ServiceImpl<MallShippingTemplatesFreeMapper, MallShippingTemplatesFree>
        implements IMallShippingTemplatesFreeService {

    @Override
    public boolean saveAll(List<FreightFreeItem> items, Long tempId) {
        List<MallShippingTemplatesFree> rows = new ArrayList<>();
        for (FreightFreeItem item : items) {
            // 分组唯一值：同一行包邮数据（同城市列表、同包邮件数与金额）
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
        return super.remove(Wrappers.<MallShippingTemplatesFree>lambdaQuery()
                .eq(MallShippingTemplatesFree::getTempId, tempId));
    }

    @Override
    public List<FreightFreeGroupVo> listGroup(Long tempId) {
        List<MallShippingTemplatesFree> list = super.list(Wrappers.<MallShippingTemplatesFree>lambdaQuery()
                .select(MallShippingTemplatesFree::getTitle, MallShippingTemplatesFree::getNumber,
                        MallShippingTemplatesFree::getPrice, MallShippingTemplatesFree::getUniqid)
                .eq(MallShippingTemplatesFree::getTempId, tempId));
        List<FreightFreeGroupVo> result = new ArrayList<>();
        if (list == null || list.isEmpty()) {
            return result;
        }
        Map<String, List<MallShippingTemplatesFree>> grouped = list.stream()
                .collect(Collectors.groupingBy(MallShippingTemplatesFree::getUniqid, LinkedHashMap::new,
                        Collectors.toList()));
        for (Map.Entry<String, List<MallShippingTemplatesFree>> entry : grouped.entrySet()) {
            String title = entry.getValue().stream()
                    .map(MallShippingTemplatesFree::getTitle)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining(","));
            MallShippingTemplatesFree free = entry.getValue().get(0);
            FreightFreeGroupVo vo = new FreightFreeGroupVo();
            vo.setTitle(title);
            vo.setNumber(free.getNumber());
            vo.setPrice(free.getPrice());
            result.add(vo);
        }
        return result;
    }

    private MallShippingTemplatesFree buildRow(Long tempId, Integer cityId, String title, FreightFreeItem item,
                                               String uniqid) {
        MallShippingTemplatesFree row = new MallShippingTemplatesFree();
        row.setTempId(tempId);
        row.setCityId(cityId);
        row.setTitle(title);
        row.setUniqid(uniqid);
        row.setNumber(item.getNumber());
        row.setPrice(item.getPrice());
        return row;
    }
}
