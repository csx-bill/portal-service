package com.bill.portal.mall.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.req.UserCreateReq;
import com.bill.portal.mall.user.req.UserFundsReq;
import com.bill.portal.mall.user.req.UserPageQuery;
import com.bill.portal.mall.user.req.UserPhoneReq;
import com.bill.portal.mall.user.req.UserSpreadReq;
import com.bill.portal.mall.user.req.UserUpdateReq;
import com.bill.portal.mall.user.vo.UserVo;

/**
 * 商城用户 Service（管理端 + 商城用户本人资料）
 * <p>
 * 资金操作写台账 mall_user_bill；推广关系变更同步双方 spread_count。
 */
public interface IMallUserService extends IService<MallUser> {

    /**
     * 用户分页，id 倒序
     */
    IPage<UserVo> page(Page<MallUser> page, UserPageQuery query);

    /**
     * 用户详情（联表分组名 / 标签名 / 上级昵称）
     */
    UserVo detail(Long id);

    /**
     * 管理端新增用户：手机号唯一（account 同步），BCrypt 密码
     */
    Long create(UserCreateReq req);

    /**
     * 编辑：地址 / 备注 / 分组 / 标签 / 推广员 / 状态；已注销用户拒绝
     */
    void update(Long id, UserUpdateReq req);

    /**
     * 修改手机号（phone 与 account 同步），查重
     */
    void updatePhone(Long id, String phone);

    /**
     * 重置密码（BCrypt）
     */
    void updatePassword(Long id, String password);

    /**
     * 资金操作：余额与积分加减，写台账；扣减不得为负、上限 99999999.99
     */
    void funds(Long id, UserFundsReq req);

    /**
     * 修改上级推广人：目标存在、不能是自己、不能成环；同步双方 spread_count
     */
    void setSpread(Long id, UserSpreadReq req);

    /**
     * 清除上级推广人
     */
    void clearSpread(Long id);

    /**
     * 商城用户本人资料（GET /mall/user/info；loginId 须为 mall_user.id）
     */
    MallUser infoById(Long id);

    /**
     * 商城用户本人修改资料（昵称 / 头像 / 性别 / 生日）
     */
    void updateProfile(Long userId, com.bill.portal.mall.user.req.UserProfileReq req);

    /**
     * 新增用户分组（名称唯一），返回分组 ID
     */
    Long saveGroup(com.bill.portal.mall.user.req.UserGroupReq req);

    /**
     * 修改用户分组（名称唯一，排除自身）
     */
    void updateGroup(Long id, com.bill.portal.mall.user.req.UserGroupReq req);

    /**
     * 删除用户分组（逻辑删除）
     */
    void deleteGroup(Long id);

    /**
     * 新增用户标签（名称唯一），返回标签 ID
     */
    Long saveTag(com.bill.portal.mall.user.req.UserTagReq req);

    /**
     * 修改用户标签（名称唯一，排除自身）
     */
    void updateTag(Long id, com.bill.portal.mall.user.req.UserTagReq req);

    /**
     * 删除用户标签（逻辑删除）
     */
    void deleteTag(Long id);

    /**
     * 资金/积分台账分页（category：money 余额，integral 积分；为空查全部），id 倒序
     */
    IPage<com.bill.portal.mall.user.entity.MallUserBill> billPage(
            Page<com.bill.portal.mall.user.entity.MallUserBill> page,
            Long userId, String category);
}
