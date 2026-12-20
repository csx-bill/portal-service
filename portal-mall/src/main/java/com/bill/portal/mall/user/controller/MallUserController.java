package com.bill.portal.mall.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.common.core.model.R;
import com.bill.portal.common.core.client.ClientContextHolder;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.entity.MallUserLevel;
import com.bill.portal.mall.user.req.UserCreateReq;
import com.bill.portal.mall.user.req.UserFundsReq;
import com.bill.portal.mall.user.req.UserPageQuery;
import com.bill.portal.mall.user.req.UserPhoneReq;
import com.bill.portal.mall.user.req.UserProfileReq;
import com.bill.portal.mall.user.req.UserSpreadReq;
import com.bill.portal.mall.user.req.UserUpdateReq;
import com.bill.portal.mall.user.service.IMallUserBrowseHistoryService;
import com.bill.portal.mall.user.service.IMallUserFavoriteService;
import com.bill.portal.mall.user.service.IMallUserLevelService;
import com.bill.portal.mall.user.service.IMallUserService;
import com.bill.portal.mall.user.support.MallUserAuth;
import com.bill.portal.mall.user.vo.UserVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商城用户管理端接口（web-mall 管理端，sys_user 令牌 + RBAC 权限码），
 * 另含商城用户本人资料接口（/info，mall-mini 令牌，ClientId 强校验）。
 */
@Tag(name = "商城-用户管理")
@Validated
@RestController
@RequestMapping("/mall/user")
@AllArgsConstructor
public class MallUserController {

    /** 商城买家客户端标识：商城用户侧接口只接受该客户端签发的令牌 */
    public static final String MALL_CLIENT_ID = "mall-mini";

    private final IMallUserService userService;
    private final IMallUserFavoriteService favoriteService;
    private final IMallUserBrowseHistoryService historyService;
    private final IMallUserLevelService levelService;

    @GetMapping("/page")
    @SaCheckPermission("user:list")
    @Operation(summary = "用户分页", description = "searchType+content 组合搜索，分组/标签 FIND_IN_SET，id 倒序")
    public R<IPage<UserVo>> page(@ParameterObject Page<MallUser> page,
                                 @ParameterObject UserPageQuery query) {
        return R.success(userService.page(page, query));
    }

    @GetMapping("/{id:\\d+}")
    @SaCheckPermission("user:list")
    @Operation(summary = "用户详情", description = "联表分组名 / 标签名 / 上级推广人昵称")
    public R<UserVo> info(@PathVariable("id") Long id) {
        return R.success(userService.detail(id));
    }

    @PostMapping
    @SaCheckPermission("user:save")
    @Operation(summary = "新增用户", description = "手机号唯一且作为登录账号；密码 BCrypt")
    public R<String> create(@Valid @RequestBody UserCreateReq req) {
        return R.success(String.valueOf(userService.create(req)));
    }

    @PutMapping("/{id}")
    @SaCheckPermission("user:update")
    @Operation(summary = "编辑用户", description = "地址 / 备注 / 分组 / 标签 / 推广员 / 状态")
    public R<Boolean> update(@PathVariable("id") Long id, @Valid @RequestBody UserUpdateReq req) {
        userService.update(id, req);
        return R.success(true);
    }

    @PutMapping("/{id}/phone")
    @SaCheckPermission("user:phone")
    @Operation(summary = "修改手机号", description = "phone 与 account 同步，查重")
    public R<Boolean> updatePhone(@PathVariable("id") Long id, @Valid @RequestBody UserPhoneReq req) {
        userService.updatePhone(id, req.getPhone());
        return R.success(true);
    }

    @PutMapping("/{id}/password")
    @SaCheckPermission("user:password")
    @Operation(summary = "重置密码", description = "BCrypt 重写")
    public R<Boolean> updatePassword(@PathVariable("id") Long id,
                                     @Valid @RequestBody com.bill.portal.mall.user.req.UserPasswordReq req) {
        userService.updatePassword(id, req.getPassword());
        return R.success(true);
    }

    @PutMapping("/{id}/funds")
    @SaCheckPermission("user:funds")
    @Operation(summary = "资金操作", description = "余额 / 积分加减并写台账 mall_user_bill；扣减不得为负")
    public R<Boolean> funds(@PathVariable("id") Long id, @Valid @RequestBody UserFundsReq req) {
        userService.funds(id, req);
        return R.success(true);
    }

    @PutMapping("/{id}/spread")
    @SaCheckPermission("user:spread")
    @Operation(summary = "修改上级推广人", description = "不能是自己 / 成环；同步双方下级人数")
    public R<Boolean> setSpread(@PathVariable("id") Long id, @Valid @RequestBody UserSpreadReq req) {
        userService.setSpread(id, req);
        return R.success(true);
    }

    @DeleteMapping("/{id}/spread")
    @SaCheckPermission("user:spread")
    @Operation(summary = "清除上级推广人", description = "无上级时拒绝")
    public R<Boolean> clearSpread(@PathVariable("id") Long id) {
        userService.clearSpread(id);
        return R.success(true);
    }

    @GetMapping("/{id:\\d+}/bill")
    @SaCheckPermission("user:list")
    @Operation(summary = "资金/积分台账分页", description = "category：money 余额，integral 积分；不传查全部，id 倒序")
    public R<IPage<com.bill.portal.mall.user.entity.MallUserBill>> billPage(
            @PathVariable("id") Long id,
            @ParameterObject Page<com.bill.portal.mall.user.entity.MallUserBill> page,
            @ParameterObject String category) {
        return R.success(userService.billPage(page, id, category));
    }

    // ==================== 商城用户本人（mall-mini 令牌） ====================

    @GetMapping("/info")
    @SaCheckLogin
    @Operation(summary = "商城用户本人资料", description = "仅接受 mall-mini 客户端签发的令牌")
    public R<com.bill.portal.mall.user.vo.UserInfoVo> info() {
        String clientId = ClientContextHolder.getClientId();
        if (!MALL_CLIENT_ID.equals(clientId)) {
            throw new CheckedException("当前客户端无权访问商城用户资料");
        }
        MallUser user = userService.infoById(StpUtil.getLoginIdAsLong());
        com.bill.portal.mall.user.vo.UserInfoVo vo = new com.bill.portal.mall.user.vo.UserInfoVo();
        vo.setId(user.getId());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setPhone(user.getPhone());
        vo.setRealName(user.getRealName());
        vo.setSex(user.getSex());
        vo.setBirthday(user.getBirthday());
        vo.setNowMoney(user.getNowMoney());
        vo.setIntegral(user.getIntegral());
        vo.setBrokeragePrice(user.getBrokeragePrice());
        vo.setIsPromoter(user.getIsPromoter());
        vo.setSpreadCount(user.getSpreadCount());
        vo.setPayCount(user.getPayCount());
        vo.setCollectCount(favoriteService.countByUser(user.getId()));
        vo.setVisitCount(historyService.countByUser(user.getId()));
        int growth = user.getGrowth() == null ? 0 : user.getGrowth();
        MallUserLevel level = levelService.levelForGrowth(growth);
        vo.setGrowth(growth);
        vo.setLevelName(level == null ? "普通会员" : level.getName());
        vo.setLevelDiscount(level == null || level.getDiscount() == null ? 100 : level.getDiscount());
        vo.setLevelBenefits(level == null ? "" : level.getBenefits());
        return R.success(vo);
    }

    @PutMapping("/profile")
    @SaCheckLogin
    @Operation(summary = "商城用户本人修改资料", description = "昵称 / 头像 / 性别 / 生日，仅 mall-mini 令牌")
    public R<Boolean> updateProfile(@Valid @RequestBody UserProfileReq req) {
        String clientId = ClientContextHolder.getClientId();
        if (!MALL_CLIENT_ID.equals(clientId)) {
            throw new CheckedException("当前客户端无权访问商城用户资料");
        }
        userService.updateProfile(StpUtil.getLoginIdAsLong(), req);
        return R.success(true);
    }

    @GetMapping("/bill")
    @SaCheckLogin
    @Operation(summary = "我的资金/积分台账", description = "category：money 余额，integral 积分；不传查全部")
    public R<IPage<com.bill.portal.mall.user.entity.MallUserBill>> myBill(
            @ParameterObject Page<com.bill.portal.mall.user.entity.MallUserBill> page,
            @RequestParam(value = "category", required = false) String category) {
        Long userId = MallUserAuth.currentUserId();
        return R.success(userService.billPage(page, userId, category));
    }
}
