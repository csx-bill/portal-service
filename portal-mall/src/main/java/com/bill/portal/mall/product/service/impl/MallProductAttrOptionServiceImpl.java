package com.bill.portal.mall.product.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.mall.product.entity.MallProductAttrOption;
import com.bill.portal.mall.product.mapper.MallProductAttrOptionMapper;
import com.bill.portal.mall.product.service.IMallProductAttrOptionService;
import org.springframework.stereotype.Service;

/**
 * 商品规格属性（规格值） Service 实现
 */
@Service
public class MallProductAttrOptionServiceImpl extends ServiceImpl<MallProductAttrOptionMapper, MallProductAttrOption> implements IMallProductAttrOptionService {
}
