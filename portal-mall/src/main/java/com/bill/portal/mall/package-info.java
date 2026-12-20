/**
 * 商城业务模块包根。
 *
 * <p>业务域一览：
 * <pre>
 * mall/
 *   product/       # 商品、SKU、分类、品牌
 *   cart/          # 购物车
 *   order/         # 订单、订单项、退款、状态机
 *   pay/           # 支付、回调、退款
 *   user/          # 商城用户、地址、收藏
 *   marketing/     # 优惠券、秒杀、拼团、满减
 *   decorate/      # 装修页面、模板、版本
 *   points/        # 积分规则、积分流水、积分商城（开关型）
 *   distribution/  # 分销（开关型）
 * </pre>
 *
 * <p>包根 {@code com.bill.portal.mall}，按业务域分包，域内固定分层：
 * <pre>
 * mall/
 *   &lt;domain&gt;/
 *     controller/   # @RestController，路由 /mall/&lt;domain&gt;，返回统一 R&lt;T&gt;
 *     service/      # 接口带 I 前缀
 *     service/impl/ # 继承 MyBatis-Plus ServiceImpl&lt;Mapper, Entity&gt;
 *     mapper/       # MP BaseMapper；复杂 SQL 写 XML（resources/mapper/&lt;域&gt;/）
 *     entity/       # @Data + @TableName(autoResultMap = true) + 继承 BaseEntity + @TableId(ASSIGN_ID)
 *     dto/ req/ vo/ # 请求/响应对象，字段加 @Schema
 * </pre>
 *
 * <p>约定：
 * <ul>
 *   <li>Controller 用 {@code @AllArgsConstructor} + {@code private final} 构造注入；权限注解
 *       {@code @SaCheckPermission("<domain>:<action>")}。</li>
 *   <li>实体表名统一 {@code mall_} 前缀；新增表需在 portal-boot 的
 *       {@code application.yml} → {@code tenant.tables} 登记，否则不会自动追加 {@code tenant_id} 条件。</li>
 *   <li>Mapper 接口加 {@code @Mapper}；XML 的 namespace 与 Mapper 接口全限定名一致。</li>
 *   <li>注释、Javadoc、日志均为中文。</li>
 * </ul>
 */
package com.bill.portal.mall;
