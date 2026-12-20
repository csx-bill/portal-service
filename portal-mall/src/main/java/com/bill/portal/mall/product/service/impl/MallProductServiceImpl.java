package com.bill.portal.mall.product.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.product.config.MallProductProperties;
import com.bill.portal.mall.product.dto.ProductAttrItem;
import com.bill.portal.mall.product.dto.ProductAttrOptionItem;
import com.bill.portal.mall.product.dto.ProductSkuItem;
import com.bill.portal.mall.product.dto.ProductStockItem;
import com.bill.portal.mall.product.entity.MallProduct;
import com.bill.portal.mall.product.entity.MallProductAttr;
import com.bill.portal.mall.product.entity.MallProductAttrOption;
import com.bill.portal.mall.product.entity.MallProductAttrValue;
import com.bill.portal.mall.product.entity.MallProductDescription;
import com.bill.portal.mall.product.mapper.MallProductMapper;
import com.bill.portal.mall.product.req.ProductPageQuery;
import com.bill.portal.mall.product.req.ProductSaveReq;
import com.bill.portal.mall.product.req.ProductStockReq;
import com.bill.portal.mall.product.req.ProductTabCountQuery;
import com.bill.portal.mall.product.service.IMallCategoryService;
import com.bill.portal.mall.product.service.IMallProductAttrOptionService;
import com.bill.portal.mall.product.service.IMallProductAttrService;
import com.bill.portal.mall.product.service.IMallProductAttrValueService;
import com.bill.portal.mall.product.service.IMallProductDescriptionService;
import com.bill.portal.mall.product.service.IMallProductGuaranteeService;
import com.bill.portal.mall.product.service.IMallProductService;
import com.bill.portal.mall.product.vo.ProductAttrOptionVo;
import com.bill.portal.mall.product.vo.ProductAttrVo;
import com.bill.portal.mall.product.vo.ProductInfoVo;
import com.bill.portal.mall.product.vo.ProductSkuVo;
import com.bill.portal.mall.product.vo.ProductTabCountVo;
import com.bill.portal.mall.product.vo.ProductVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 商品 Service 实现
 * <p>
 * 页签类型：1 出售中（已上架），2 仓库中（未上架），3 已售罄，4 警戒库存
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallProductServiceImpl extends ServiceImpl<MallProductMapper, MallProduct> implements IMallProductService {

    /** 页签名称，下标 + 1 即页签类型 */
    private static final List<String> TAB_NAMES = List.of("出售中商品", "仓库中商品", "已经售馨商品", "警戒库存");

    private final IMallProductAttrService productAttrService;

    private final IMallProductAttrOptionService productAttrOptionService;

    private final IMallProductAttrValueService productAttrValueService;

    private final IMallProductDescriptionService productDescriptionService;

    private final IMallCategoryService categoryService;

    private final IMallProductGuaranteeService guaranteeService;

    private final MallProductProperties properties;

    @Override
    public IPage<ProductVo> page(Page<MallProduct> page, ProductPageQuery query) {
        IPage<MallProduct> result = super.page(page, buildListWrapper(query.getType(), query.getKeywords(),
                query.getCateId()));
        if (CollUtil.isEmpty(result.getRecords())) {
            return result.convert(product -> BeanUtil.copyProperties(product, ProductVo.class));
        }
        // 批量查分类名，避免逐行查询
        Set<Long> cateIds = new LinkedHashSet<>();
        result.getRecords().forEach(product -> cateIds.addAll(parseIds(product.getCateId())));
        Map<Long, String> categoryNameMap = categoryService.nameMap(cateIds);
        return result.convert(product -> {
            ProductVo vo = BeanUtil.copyProperties(product, ProductVo.class);
            vo.setCateValues(joinCategoryNames(product.getCateId(), categoryNameMap));
            vo.setAddTime(product.getCreateTime());
            return vo;
        });
    }

    @Override
    public List<ProductTabCountVo> tabCount(ProductTabCountQuery query) {
        List<ProductTabCountVo> headers = new ArrayList<>();
        for (int type = 1; type <= TAB_NAMES.size(); type++) {
            long count = super.count(buildListWrapper(type, query.getKeywords(), query.getCateId()));
            headers.add(new ProductTabCountVo((int) count, TAB_NAMES.get(type - 1), type));
        }
        return headers;
    }

    @Override
    public ProductInfoVo info(Long id) {
        MallProduct product = requireProduct(id, "未找到对应商品信息");
        ProductInfoVo vo = BeanUtil.copyProperties(product, ProductInfoVo.class);
        vo.setAddTime(product.getCreateTime());
        // 规格及规格值
        List<MallProductAttr> attrList = productAttrService.list(Wrappers.<MallProductAttr>lambdaQuery()
                .eq(MallProductAttr::getProductId, product.getId()));
        List<ProductAttrVo> attrVoList = new ArrayList<>();
        if (CollUtil.isNotEmpty(attrList)) {
            Map<Long, List<MallProductAttrOption>> optionMap = productAttrOptionService.list(
                            Wrappers.<MallProductAttrOption>lambdaQuery()
                                    .in(MallProductAttrOption::getAttrId,
                                            attrList.stream().map(MallProductAttr::getId).toList())
                                    .orderByAsc(MallProductAttrOption::getSort)
                                    .orderByAsc(MallProductAttrOption::getId))
                    .stream()
                    .collect(Collectors.groupingBy(MallProductAttrOption::getAttrId));
            for (MallProductAttr attr : attrList) {
                ProductAttrVo attrVo = new ProductAttrVo();
                attrVo.setAttrName(attr.getAttrName());
                attrVo.setAttrValues(attr.getAttrValues());
                attrVo.setIsShowImage(attr.getIsShowImage());
                attrVo.setOptionList(optionMap.getOrDefault(attr.getId(), new ArrayList<>()).stream()
                        .map(option -> {
                            ProductAttrOptionVo optionVo = new ProductAttrOptionVo();
                            optionVo.setValue(option.getOptionName());
                            optionVo.setImage(option.getImage());
                            optionVo.setSort(option.getSort());
                            return optionVo;
                        })
                        .toList());
                attrVoList.add(attrVo);
            }
        }
        vo.setAttr(attrVoList);
        // SKU
        vo.setAttrValue(loadSkus(List.of(product.getId())).getOrDefault(product.getId(), new ArrayList<>()));
        // 详情
        vo.setContent(loadContents(List.of(product.getId())).get(product.getId()));
        // 保障服务
        List<Long> guaranteeIds = parseIds(product.getGuaranteeIds()).stream().filter(gid -> gid != 0).toList();
        if (!guaranteeIds.isEmpty()) {
            vo.setGuaranteeList(guaranteeService.findByIdList(guaranteeIds));
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ProductSaveReq req) {
        checkSpec(req);
        MallProduct product = toProduct(req);
        // 新增的商品默认未上架，进入「仓库中」
        product.setIsShow(false);
        super.save(product);
        // 规格与规格值
        saveAttrs(product.getId(), req.getAttr());
        // SKU
        List<MallProductAttrValue> skuList = new ArrayList<>();
        for (ProductSkuItem item : req.getAttrValue()) {
            MallProductAttrValue sku = toSku(item, req.getAttr());
            sku.setProductId(product.getId());
            skuList.add(sku);
        }
        productAttrValueService.saveBatch(skuList);
        saveDescription(product.getId(), req.getContent());
        return product.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ProductSaveReq req) {
        if (req.getId() == null) {
            throw new CheckedException("商品ID不能为空");
        }
        checkSpec(req);
        MallProduct exist = requireProduct(req.getId(), "商品不存在");
        MallProduct product = toProduct(req);
        product.setId(exist.getId());
        super.updateById(product);
        // 规格与规格值整体重建
        productAttrService.remove(Wrappers.<MallProductAttr>lambdaQuery()
                .eq(MallProductAttr::getProductId, exist.getId()));
        productAttrOptionService.remove(Wrappers.<MallProductAttrOption>lambdaQuery()
                .eq(MallProductAttrOption::getProductId, exist.getId()));
        saveAttrs(exist.getId(), req.getAttr());
        // SKU：带 id 且属于该商品的原地更新（其它模块按 SKU id 关联，id 不能变），其余逻辑删除后新增
        Set<Long> existingIds = productAttrValueService.list(Wrappers.<MallProductAttrValue>lambdaQuery()
                        .eq(MallProductAttrValue::getProductId, exist.getId()))
                .stream()
                .map(MallProductAttrValue::getId)
                .collect(Collectors.toSet());
        List<MallProductAttrValue> keepList = new ArrayList<>();
        List<MallProductAttrValue> addList = new ArrayList<>();
        for (ProductSkuItem item : req.getAttrValue()) {
            MallProductAttrValue sku = toSku(item, req.getAttr());
            sku.setProductId(exist.getId());
            if (item.getId() != null && !item.getId().equals(0L) && existingIds.contains(item.getId())) {
                sku.setId(item.getId());
                keepList.add(sku);
            } else {
                addList.add(sku);
            }
        }
        for (MallProductAttrValue sku : keepList) {
            productAttrValueService.updateById(sku);
        }
        productAttrValueService.remove(Wrappers.<MallProductAttrValue>lambdaQuery()
                .eq(MallProductAttrValue::getProductId, exist.getId())
                .notIn(!keepList.isEmpty(), MallProductAttrValue::getId,
                        keepList.stream().map(MallProductAttrValue::getId).toList()));
        if (!addList.isEmpty()) {
            productAttrValueService.saveBatch(addList);
        }
        saveDescription(exist.getId(), req.getContent());
    }

    @Override
    public void delete(Long id) {
        MallProduct product = requireProduct(id, "商品不存在");
        // 逻辑删除：商品连同它在各页签里的出现一起消失，数据仍可从库里找回
        super.removeById(product.getId());
    }

    @Override
    public void onSale(Long id) {
        MallProduct product = requireProduct(id, "商品不存在");
        if (Boolean.TRUE.equals(product.getIsShow())) {
            return;
        }
        super.update(Wrappers.<MallProduct>lambdaUpdate()
                .set(MallProduct::getIsShow, true)
                .set(MallProduct::getUpdateTime, LocalDateTime.now())
                .eq(MallProduct::getId, product.getId()));
    }

    @Override
    public void offSale(Long id) {
        MallProduct product = requireProduct(id, "商品不存在");
        if (!Boolean.TRUE.equals(product.getIsShow())) {
            return;
        }
        super.update(Wrappers.<MallProduct>lambdaUpdate()
                .set(MallProduct::getIsShow, false)
                .set(MallProduct::getUpdateTime, LocalDateTime.now())
                .eq(MallProduct::getId, product.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addStock(ProductStockReq req) {
        MallProduct product = requireProduct(req.getId(), "商品不存在");
        List<ProductStockItem> items = req.getAttrValueList();
        List<Long> skuIds = items.stream().map(ProductStockItem::getId).distinct().toList();
        if (skuIds.size() != items.size()) {
            throw new CheckedException("有重复的商品规格属性ID");
        }
        Map<Long, Integer> versionMap = productAttrValueService.list(
                        Wrappers.<MallProductAttrValue>lambdaQuery()
                                .eq(MallProductAttrValue::getProductId, product.getId())
                                .in(MallProductAttrValue::getId, skuIds))
                .stream()
                .collect(Collectors.toMap(MallProductAttrValue::getId, MallProductAttrValue::getVersion));
        if (versionMap.size() != skuIds.size()) {
            throw new CheckedException("商品规格属性ID数组数据异常，请刷新后再试");
        }
        int totalStock = items.stream().mapToInt(ProductStockItem::getAddStock).sum();
        // 商品库存累加
        boolean productUpdated = super.update(Wrappers.<MallProduct>lambdaUpdate()
                .setSql("stock = stock + " + totalStock)
                .setSql("version = version + 1")
                .set(MallProduct::getUpdateTime, LocalDateTime.now())
                .eq(MallProduct::getId, product.getId()));
        if (!productUpdated) {
            throw new CheckedException("更新普通商品库存失败,商品id = " + product.getId());
        }
        // SKU 库存累加，带 version 做并发控制
        for (ProductStockItem item : items) {
            boolean updated = productAttrValueService.update(Wrappers.<MallProductAttrValue>lambdaUpdate()
                    .setSql("stock = stock + " + item.getAddStock())
                    .setSql("version = version + 1")
                    .set(MallProductAttrValue::getUpdateTime, LocalDateTime.now())
                    .eq(MallProductAttrValue::getId, item.getId())
                    .eq(MallProductAttrValue::getVersion, versionMap.get(item.getId())));
            if (!updated) {
                throw new CheckedException("更新商品attrValue失败，attrValueId = " + item.getId());
            }
        }
    }

    @Override
    public boolean isUseShippingTemplate(Long templateId) {
        return super.count(Wrappers.<MallProduct>lambdaQuery().eq(MallProduct::getTempId, templateId)) > 0;
    }

    // ==================================== 列表 ====================================

    /**
     * 按页签类型 + 关键字 + 分类构造查询条件，按排序值倒序、ID 倒序
     */
    private LambdaQueryWrapper<MallProduct> buildListWrapper(Integer type, String keywords, String cateId) {
        LambdaQueryWrapper<MallProduct> lqw = Wrappers.lambdaQuery();
        switch (type == null ? 0 : type) {
            case 1 -> // 出售中（已上架）
                    lqw.eq(MallProduct::getIsShow, true);
            case 2 -> // 仓库中（未上架）
                    lqw.eq(MallProduct::getIsShow, false);
            case 3 -> // 已售罄
                    lqw.le(MallProduct::getStock, 0);
            case 4 -> // 警戒库存
                    lqw.le(MallProduct::getStock, properties.getStockWarning());
            default -> {
            }
        }
        // 关键字：商品ID、商品名称、关键字
        if (StringUtils.hasText(keywords)) {
            lqw.and(w -> w.eq(MallProduct::getId, keywords)
                    .or()
                    .like(MallProduct::getStoreName, keywords)
                    .or()
                    .like(MallProduct::getKeyword, keywords));
        }
        applyCateIdFilter(lqw, cateId);
        lqw.orderByDesc(MallProduct::getSort).orderByDesc(MallProduct::getId);
        return lqw;
    }

    /**
     * 分类过滤：商品分类 id 串里包含任一选中分类即命中
     */
    private void applyCateIdFilter(LambdaQueryWrapper<MallProduct> lqw, String cateId) {
        List<String> ids = StringUtils.hasText(cateId)
                ? Arrays.stream(cateId.split(",")).map(String::trim).filter(s -> s.matches("\\d+")).toList()
                : new ArrayList<>();
        if (ids.isEmpty()) {
            return;
        }
        String sql = IntStream.range(0, ids.size())
                .mapToObj(i -> "find_in_set({" + i + "}, cate_id)")
                .collect(Collectors.joining(" or "));
        lqw.apply("(" + sql + ")", ids.toArray());
    }

    private Map<Long, List<ProductSkuVo>> loadSkus(List<Long> productIds) {
        return productAttrValueService.list(Wrappers.<MallProductAttrValue>lambdaQuery()
                        .in(MallProductAttrValue::getProductId, productIds)
                        .orderByAsc(MallProductAttrValue::getId))
                .stream()
                .map(this::toSkuVo)
                .collect(Collectors.groupingBy(ProductSkuVo::getProductId));
    }

    private Map<Long, String> loadContents(List<Long> productIds) {
        return productDescriptionService.list(Wrappers.<MallProductDescription>lambdaQuery()
                        .select(MallProductDescription::getProductId, MallProductDescription::getDescription)
                        .in(MallProductDescription::getProductId, productIds))
                .stream()
                .collect(Collectors.toMap(MallProductDescription::getProductId, d -> d.getDescription(), (a, b) -> a,
                        HashMap::new));
    }

    // ==================================== 保存 ====================================

    /**
     * 单规格商品只能有一条 SKU，且每个规格至少有一个规格值
     */
    private void checkSpec(ProductSaveReq req) {
        if (Boolean.FALSE.equals(req.getSpecType()) && req.getAttrValue().size() > 1) {
            throw new CheckedException("单规格商品属性值不能大于1");
        }
        for (ProductAttrItem attr : req.getAttr()) {
            if (CollUtil.isEmpty(attr.getOptionList())) {
                throw new CheckedException("规格属性值不能为空");
            }
        }
    }

    /**
     * 请求转商品实体：售价 / 市场价 / 成本价取售价最低的 SKU，库存为 SKU 库存合计
     */
    private MallProduct toProduct(ProductSaveReq req) {
        MallProduct product = new MallProduct();
        product.setImage(req.getImage());
        product.setSliderImage(req.getSliderImage());
        product.setStoreName(req.getStoreName());
        product.setKeyword(req.getKeyword());
        product.setCateId(normalizeIds(req.getCateId()));
        product.setBrandId(req.getBrandId() == null ? 0L : req.getBrandId());
        product.setUnitName(req.getUnitName());
        product.setSort(req.getSort() == null ? 0 : req.getSort());
        product.setIsHot(Boolean.TRUE.equals(req.getIsHot()));
        product.setIsBenefit(Boolean.TRUE.equals(req.getIsBenefit()));
        product.setIsBest(Boolean.TRUE.equals(req.getIsBest()));
        product.setIsNew(Boolean.TRUE.equals(req.getIsNew()));
        product.setIsGood(Boolean.TRUE.equals(req.getIsGood()));
        product.setFicti(req.getFicti() == null ? 0 : req.getFicti());
        product.setTempId(req.getTempId());
        product.setSpecType(req.getSpecType());
        product.setGuaranteeIds(req.getGuaranteeIds());
        ProductSkuItem minSku = req.getAttrValue().stream()
                .min(Comparator.comparing(ProductSkuItem::getPrice))
                .orElseThrow(() -> new CheckedException("商品属性详情不能为空"));
        product.setPrice(minSku.getPrice());
        product.setOtPrice(minSku.getOtPrice());
        product.setCost(minSku.getCost());
        product.setStock(req.getAttrValue().stream().mapToInt(sku -> sku.getStock() == null ? 0 : sku.getStock()).sum());
        return product;
    }

    /**
     * 保存规格与规格值（规格值按规格名一一对应，排序为空的按 0 处理）
     */
    private void saveAttrs(Long productId, List<ProductAttrItem> attrItems) {
        for (ProductAttrItem item : attrItems) {
            MallProductAttr attr = new MallProductAttr();
            attr.setProductId(productId);
            attr.setAttrName(item.getAttrName());
            attr.setAttrValues(item.getAttrValues());
            attr.setIsShowImage(Boolean.TRUE.equals(item.getIsShowImage()));
            productAttrService.save(attr);
            List<MallProductAttrOption> options = new ArrayList<>();
            for (ProductAttrOptionItem optionItem : item.getOptionList()) {
                MallProductAttrOption option = new MallProductAttrOption();
                option.setProductId(productId);
                option.setAttrId(attr.getId());
                option.setOptionName(optionItem.getOptionName());
                option.setSort(optionItem.getSort() == null ? 0 : optionItem.getSort());
                option.setImage(StringUtils.hasText(optionItem.getImage()) ? optionItem.getImage() : "");
                options.add(option);
            }
            if (!options.isEmpty()) {
                productAttrOptionService.saveBatch(options);
            }
        }
    }

    /**
     * SKU 项转实体：suk 为属性对应关系的值按规格顺序用逗号拼接
     * （不依赖 attrValue 的键顺序：库里的 JSON 列会重排键，调用方原样回传时顺序可能已经变了）
     */
    private MallProductAttrValue toSku(ProductSkuItem item, List<ProductAttrItem> attrs) {
        MallProductAttrValue sku = new MallProductAttrValue();
        sku.setStock(item.getStock());
        sku.setPrice(item.getPrice());
        sku.setImage(item.getImage());
        sku.setCost(item.getCost());
        sku.setOtPrice(item.getOtPrice());
        sku.setWeight(item.getWeight());
        sku.setVolume(item.getVolume());
        sku.setBarCode(item.getBarCode());
        sku.setIsDefault(Boolean.TRUE.equals(item.getIsDefault()));
        sku.setIsShow(item.getIsShow() == null || item.getIsShow());
        LinkedHashMap<String, String> attrValue = item.getAttrValue() == null ? null : new LinkedHashMap<>(item.getAttrValue());
        sku.setAttrValue(attrValue);
        sku.setSuk(joinSuk(attrValue, attrs));
        return sku;
    }

    /**
     * 按规格顺序取属性值；attrValue 里不属于任何规格的键按原顺序排在最后
     */
    private String joinSuk(Map<String, String> attrValue, List<ProductAttrItem> attrs) {
        if (attrValue == null || attrValue.isEmpty()) {
            return "";
        }
        List<String> values = new ArrayList<>();
        Set<String> names = new LinkedHashSet<>();
        for (ProductAttrItem attr : attrs) {
            String name = attr.getAttrName();
            if (name != null && attrValue.containsKey(name)) {
                values.add(attrValue.get(name));
                names.add(name);
            }
        }
        for (Map.Entry<String, String> entry : attrValue.entrySet()) {
            if (!names.contains(entry.getKey())) {
                values.add(entry.getValue());
            }
        }
        return String.join(",", values);
    }

    /**
     * 保存商品详情（整体覆盖，空内容存空串）
     */
    private void saveDescription(Long productId, String content) {
        productDescriptionService.remove(Wrappers.<MallProductDescription>lambdaQuery()
                .eq(MallProductDescription::getProductId, productId));
        MallProductDescription description = new MallProductDescription();
        description.setProductId(productId);
        description.setDescription(StringUtils.hasText(content) ? content : "");
        productDescriptionService.save(description);
    }

    private ProductSkuVo toSkuVo(MallProductAttrValue sku) {
        ProductSkuVo vo = BeanUtil.copyProperties(sku, ProductSkuVo.class);
        vo.setAttrArr(StringUtils.hasText(sku.getSuk()) ? sku.getSuk().split(",") : new String[0]);
        return vo;
    }

    private MallProduct requireProduct(Long id, String notExistMessage) {
        MallProduct product = id == null ? null : super.getById(id);
        if (product == null) {
            throw new CheckedException(notExistMessage);
        }
        return product;
    }

    /**
     * 分类 id 串归一化：去空白、去非数字项、去重
     */
    private String normalizeIds(String idStr) {
        List<Long> ids = parseIds(idStr);
        return ids.isEmpty() ? "" : ids.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    private List<Long> parseIds(String idStr) {
        if (!StringUtils.hasText(idStr)) {
            return new ArrayList<>();
        }
        return Arrays.stream(idStr.split(","))
                .map(String::trim)
                .filter(s -> s.matches("\\d+"))
                .map(Long::valueOf)
                .distinct()
                .toList();
    }

    private String joinCategoryNames(String cateId, Map<Long, String> nameMap) {
        List<String> names = parseIds(cateId).stream()
                .map(nameMap::get)
                .filter(Objects::nonNull)
                .toList();
        return names.isEmpty() ? "" : String.join(",", names);
    }
}
