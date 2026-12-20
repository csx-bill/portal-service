package com.bill.portal.mall.product.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.mall.product.entity.MallProductDescription;
import com.bill.portal.mall.product.mapper.MallProductDescriptionMapper;
import com.bill.portal.mall.product.service.IMallProductDescriptionService;
import org.springframework.stereotype.Service;

/**
 * 商品详情 Service 实现
 */
@Service
public class MallProductDescriptionServiceImpl extends ServiceImpl<MallProductDescriptionMapper, MallProductDescription> implements IMallProductDescriptionService {
}
