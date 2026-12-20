/**
 * 支付域：支付、回调、退款。
 *
 * <p>路由前缀 {@code /mall/pay}，表前缀建议 {@code mall_pay_*}。
 * 第三方支付回调为匿名调用，接口需加 {@code @SaIgnore} 并登记到 portal-boot {@code security.ignore-urls}。
 */
package com.bill.portal.mall.pay;
