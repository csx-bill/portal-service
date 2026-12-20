package com.bill.portal.mall.product.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.mall.product.entity.MallProductAttr;
import com.bill.portal.mall.product.mapper.MallProductAttrMapper;
import com.bill.portal.mall.product.service.IMallProductAttrService;
import org.springframework.stereotype.Service;

/**
 * 商品属性（规格名） Service 实现
 */
@Service
public class MallProductAttrServiceImpl extends ServiceImpl<MallProductAttrMapper, MallProductAttr> implements IMallProductAttrService {
}
