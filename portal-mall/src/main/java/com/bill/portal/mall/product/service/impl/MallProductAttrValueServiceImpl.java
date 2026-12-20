package com.bill.portal.mall.product.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.mall.product.entity.MallProductAttrValue;
import com.bill.portal.mall.product.mapper.MallProductAttrValueMapper;
import com.bill.portal.mall.product.service.IMallProductAttrValueService;
import org.springframework.stereotype.Service;

/**
 * 商品属性值（SKU） Service 实现
 */
@Service
public class MallProductAttrValueServiceImpl extends ServiceImpl<MallProductAttrValueMapper, MallProductAttrValue> implements IMallProductAttrValueService {
}
