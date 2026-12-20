package com.bill.portal.mall.order.support;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bill.portal.mall.order.dto.OrderItemDraft;
import com.bill.portal.mall.product.entity.MallShippingTemplates;
import com.bill.portal.mall.product.entity.MallShippingTemplatesFree;
import com.bill.portal.mall.product.entity.MallShippingTemplatesRegion;
import com.bill.portal.mall.product.service.IMallShippingTemplatesFreeService;
import com.bill.portal.mall.product.service.IMallShippingTemplatesRegionService;
import com.bill.portal.mall.product.service.IMallShippingTemplatesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 运费计算（按商品运费模板分组）
 * <p>
 * 模板类型：1 按件数，2 按重量，3 按体积；包邮方式：0 全国包邮，1 部分包邮（仅区域行内城市收费），
 * 2 不包邮（先看包邮规则，再按区域行收费，区域行优先精确匹配城市，找不到回退到 city_id=0）。
 * 没有收货城市或模板缺失时不计运费。
 */
@Component
@RequiredArgsConstructor
public class MallFreightCalculator {

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.UNNECESSARY);

    private final IMallShippingTemplatesService templatesService;
    private final IMallShippingTemplatesFreeService freeService;
    private final IMallShippingTemplatesRegionService regionService;

    /**
     * 计算一批商品发往指定城市的运费
     *
     * @param items  商品行（含运费模板 ID、重量、体积）
     * @param cityId 收货地址的区/市 ID（mall_region.city_id）
     */
    public BigDecimal calculate(List<OrderItemDraft> items, Integer cityId) {
        if (items == null || items.isEmpty() || cityId == null || cityId <= 0) {
            return ZERO;
        }
        Map<Long, FreightSum> sums = new LinkedHashMap<>();
        for (OrderItemDraft item : items) {
            if (item.getTempId() == null) {
                continue;
            }
            sums.computeIfAbsent(item.getTempId(), key -> new FreightSum()).add(item);
        }
        if (sums.isEmpty()) {
            return ZERO;
        }
        Set<Long> tempIds = sums.keySet();
        Map<Long, MallShippingTemplates> templateMap = templatesService.listByIds(tempIds).stream()
                .collect(Collectors.toMap(MallShippingTemplates::getId, Function.identity()));
        Map<Long, MallShippingTemplatesFree> freeMap = freeService.list(
                        Wrappers.<MallShippingTemplatesFree>lambdaQuery()
                                .in(MallShippingTemplatesFree::getTempId, tempIds)
                                .eq(MallShippingTemplatesFree::getCityId, cityId))
                .stream()
                .collect(Collectors.toMap(MallShippingTemplatesFree::getTempId, Function.identity(),
                        (first, second) -> first));
        Map<String, MallShippingTemplatesRegion> regionMap = regionService.list(
                        Wrappers.<MallShippingTemplatesRegion>lambdaQuery()
                                .in(MallShippingTemplatesRegion::getTempId, tempIds)
                                .in(MallShippingTemplatesRegion::getCityId, cityId, 0))
                .stream()
                .collect(Collectors.toMap(
                        region -> region.getTempId() + "#" + region.getCityId(),
                        Function.identity(), (first, second) -> first));

        BigDecimal postage = BigDecimal.ZERO;
        for (Map.Entry<Long, FreightSum> entry : sums.entrySet()) {
            Long tempId = entry.getKey();
            FreightSum sum = entry.getValue();
            MallShippingTemplates template = templateMap.get(tempId);
            if (template == null || template.getAppoint() == null || template.getAppoint() == 0) {
                continue;
            }
            if (template.getAppoint() == 2) {
                MallShippingTemplatesFree free = freeMap.get(tempId);
                if (free != null && freeReached(sum, template.getType(), free)) {
                    continue;
                }
            }
            MallShippingTemplatesRegion region = regionMap.get(tempId + "#" + cityId);
            if (template.getAppoint() == 1 && region == null) {
                continue;
            }
            if (region == null) {
                region = regionMap.get(tempId + "#0");
            }
            if (region == null) {
                continue;
            }
            postage = postage.add(regionFee(template.getType(), region, sum));
        }
        return postage.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 包邮规则是否达成：满金额或满件数 / 重量 / 体积
     */
    private boolean freeReached(FreightSum sum, Integer type, MallShippingTemplatesFree free) {
        if (free.getPrice() != null && sum.totalPrice.compareTo(free.getPrice()) >= 0) {
            return true;
        }
        if (free.getNumber() == null) {
            return false;
        }
        BigDecimal measure = measure(sum, type);
        return measure != null && measure.compareTo(free.getNumber()) >= 0;
    }

    /**
     * 区域行首件 / 续件运费
     */
    private BigDecimal regionFee(Integer type, MallShippingTemplatesRegion region, FreightSum sum) {
        BigDecimal firstPrice = region.getFirstPrice() == null ? BigDecimal.ZERO : region.getFirstPrice();
        BigDecimal first = region.getFirst() == null ? BigDecimal.ZERO : region.getFirst();
        BigDecimal renewal = region.getRenewal() == null ? BigDecimal.ZERO : region.getRenewal();
        BigDecimal renewalPrice = region.getRenewalPrice() == null ? BigDecimal.ZERO : region.getRenewalPrice();
        BigDecimal measure = type != null && type == 1
                ? BigDecimal.valueOf(sum.totalNum)
                : measure(sum, type);
        if (measure == null || measure.compareTo(first) <= 0) {
            return firstPrice;
        }
        if (renewal.compareTo(BigDecimal.ZERO) <= 0) {
            return firstPrice;
        }
        BigDecimal times = measure.subtract(first).divide(renewal, 0, RoundingMode.UP);
        return firstPrice.add(renewalPrice.multiply(times));
    }

    private BigDecimal measure(FreightSum sum, Integer type) {
        if (type == null) {
            return null;
        }
        return switch (type) {
            case 1 -> BigDecimal.valueOf(sum.totalNum);
            case 2 -> sum.weight;
            case 3 -> sum.volume;
            default -> null;
        };
    }

    /**
     * 同一运费模板下的商品汇总
     */
    private static class FreightSum {

        private BigDecimal totalPrice = BigDecimal.ZERO;

        private int totalNum;

        private BigDecimal weight = BigDecimal.ZERO;

        private BigDecimal volume = BigDecimal.ZERO;

        private void add(OrderItemDraft item) {
            BigDecimal price = item.getPrice() == null ? BigDecimal.ZERO : item.getPrice();
            int num = item.getPayNum() == null ? 0 : item.getPayNum();
            totalPrice = totalPrice.add(price.multiply(BigDecimal.valueOf(num)));
            totalNum += num;
            weight = weight.add((item.getWeight() == null ? BigDecimal.ZERO : item.getWeight())
                    .multiply(BigDecimal.valueOf(num)));
            volume = volume.add((item.getVolume() == null ? BigDecimal.ZERO : item.getVolume())
                    .multiply(BigDecimal.valueOf(num)));
        }
    }
}