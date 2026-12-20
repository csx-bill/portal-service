package com.bill.portal.mall.user.service.impl;

import cn.dev33.satoken.secure.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.marketing.service.IMallCouponUserService;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.entity.MallUserBill;
import com.bill.portal.mall.user.entity.MallUserGroup;
import com.bill.portal.mall.user.entity.MallUserTag;
import com.bill.portal.mall.user.mapper.MallUserBillMapper;
import com.bill.portal.mall.user.mapper.MallUserGroupMapper;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import com.bill.portal.mall.user.mapper.MallUserTagMapper;
import com.bill.portal.mall.user.req.UserCreateReq;
import com.bill.portal.mall.user.req.UserFundsReq;
import com.bill.portal.mall.user.req.UserPageQuery;
import com.bill.portal.mall.user.req.UserProfileReq;
import com.bill.portal.mall.user.req.UserSpreadReq;
import com.bill.portal.mall.user.req.UserGroupReq;
import com.bill.portal.mall.user.req.UserTagReq;
import com.bill.portal.mall.user.req.UserUpdateReq;
import com.bill.portal.mall.user.service.IMallUserLevelService;
import com.bill.portal.mall.user.service.IMallUserService;
import com.bill.portal.mall.user.vo.UserVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商城用户 Service 实现
 * <p>
 * 密码统一 BCrypt；资金操作在事务内更新账户并写台账；推广关系变更同步双方 spread_count。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallUserServiceImpl extends ServiceImpl<MallUserMapper, MallUser>
        implements IMallUserService {

    /** 资金/积分上限（与参考一致） */
    private static final BigDecimal MONEY_MAX = new BigDecimal("99999999.99");
    private static final int INTEGRAL_MAX = 99_999_999;

    private final MallUserGroupMapper groupMapper;
    private final MallUserTagMapper tagMapper;
    private final MallUserBillMapper billMapper;
    private final IMallUserLevelService levelService;
    private final IMallCouponUserService couponUserService;

    @Override
    public IPage<UserVo> page(Page<MallUser> page, UserPageQuery query) {
        LambdaQueryWrapper<MallUser> lqw = Wrappers.lambdaQuery();
        if (StringUtils.hasText(query.getContent())) {
            String content = query.getContent().trim();
            String type = query.getSearchType();
            if ("uid".equals(type)) {
                try {
                    lqw.eq(MallUser::getId, Long.valueOf(content));
                } catch (NumberFormatException e) {
                    // 非数字 uid：按无匹配处理
                    lqw.eq(MallUser::getId, -1L);
                }
            } else if ("phone".equals(type)) {
                lqw.like(MallUser::getPhone, content);
            } else if ("nickname".equals(type)) {
                lqw.like(MallUser::getNickname, content);
            } else {
                lqw.and(w -> w.like(MallUser::getPhone, content)
                        .or().like(MallUser::getNickname, content));
            }
        }
        if (StringUtils.hasText(query.getGroupId())) {
            List<String> groupIds = splitIds(query.getGroupId());
            lqw.and(w -> {
                for (String id : groupIds) {
                    w.or(w2 -> w2.apply("FIND_IN_SET({0}, group_id)", id));
                }
            });
        }
        if (StringUtils.hasText(query.getTagId())) {
            List<String> tagIds = splitIds(query.getTagId());
            lqw.and(w -> {
                for (String id : tagIds) {
                    w.or(w2 -> w2.apply("FIND_IN_SET({0}, tag_id)", id));
                }
            });
        }
        if (StringUtils.hasText(query.getUserType())) {
            lqw.eq(MallUser::getUserType, query.getUserType());
        }
        if (query.getStatus() != null) {
            lqw.eq(MallUser::getStatus, query.getStatus());
        }
        if (query.getIsPromoter() != null) {
            lqw.eq(MallUser::getIsPromoter, query.getIsPromoter());
        }
        if (query.getPayCount() != null) {
            Integer count = query.getPayCount();
            if (count == 0) {
                lqw.eq(MallUser::getPayCount, 0);
            } else {
                lqw.ge(MallUser::getPayCount, count);
            }
        }
        if (query.getSex() != null) {
            lqw.eq(MallUser::getSex, query.getSex());
        }
        if (StringUtils.hasText(query.getDateLimit()) && query.getDateLimit().contains(",")) {
            String[] parts = query.getDateLimit().split(",");
            if (parts.length == 2) {
                lqw.ge(MallUser::getCreateTime, LocalDate.parse(parts[0].trim()).atStartOfDay());
                lqw.le(MallUser::getCreateTime, LocalDate.parse(parts[1].trim()).atTime(23, 59, 59));
            }
        }
        lqw.orderByDesc(MallUser::getId);
        return super.page(page, lqw).convert(this::toVo);
    }

    @Override
    public UserVo detail(Long id) {
        MallUser user = super.getById(id);
        if (user == null) {
            throw new CheckedException("用户不存在");
        }
        return toVo(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(UserCreateReq req) {
        long dup = super.count(Wrappers.<MallUser>lambdaQuery().eq(MallUser::getPhone, req.getPhone()));
        if (dup > 0) {
            throw new CheckedException("该手机号已注册");
        }
        MallUser user = new MallUser();
        user.setPhone(req.getPhone());
        user.setAccount(req.getPhone());
        user.setPassword(BCrypt.hashpw(req.getPassword(), BCrypt.gensalt()));
        user.setNickname(StringUtils.hasText(req.getNickname())
                ? req.getNickname() : defaultNickname(req.getPhone()));
        user.setRealName(req.getRealName());
        user.setNowMoney(BigDecimal.ZERO);
        user.setBrokeragePrice(BigDecimal.ZERO);
        user.setIntegral(0);
        user.setPayCount(0);
        user.setSpreadCount(0);
        user.setStatus(req.getStatus());
        user.setIsPromoter(req.getIsPromoter());
        user.setUserType("mall-mini");
        user.setLoginType("mall-mini");
        if (Boolean.TRUE.equals(req.getIsPromoter())) {
            user.setPromoterTime(LocalDateTime.now());
        }
        super.save(user);
        couponUserService.grantNewUserCoupons(user.getId());
        return user.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, UserUpdateReq req) {
        MallUser user = requireActiveUser(id);
        user.setAddres(req.getAddres());
        user.setMark(req.getMark());
        user.setGroupId(req.getGroupId());
        user.setTagId(req.getTagId());
        user.setIsPromoter(req.getIsPromoter());
        user.setStatus(req.getStatus());
        super.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePhone(Long id, String phone) {
        MallUser user = requireActiveUser(id);
        long dup = super.count(Wrappers.<MallUser>lambdaQuery()
                .eq(MallUser::getPhone, phone)
                .ne(MallUser::getId, id));
        if (dup > 0) {
            throw new CheckedException("该手机号已被其他用户使用");
        }
        user.setPhone(phone);
        user.setAccount(phone);
        super.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePassword(Long id, String password) {
        MallUser user = requireActiveUser(id);
        user.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
        super.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void funds(Long id, UserFundsReq req) {
        MallUser user = requireActiveUser(id);
        boolean hasMoney = req.getMoneyType() != null && req.getMoney() != null;
        boolean hasIntegral = req.getIntegralType() != null && req.getIntegral() != null;
        if (!hasMoney && !hasIntegral) {
            throw new CheckedException("请至少填写一项资金或积分操作");
        }
        if (hasMoney) {
            BigDecimal result = req.getMoneyType() == 1
                    ? user.getNowMoney().add(req.getMoney())
                    : user.getNowMoney().subtract(req.getMoney());
            if (result.compareTo(BigDecimal.ZERO) < 0) {
                throw new CheckedException("扣减后余额不能为负数");
            }
            if (result.compareTo(MONEY_MAX) > 0) {
                throw new CheckedException("余额超出上限");
            }
            user.setNowMoney(result);
            saveBill(id, "money", req.getMoneyType() == 1 ? "system_add" : "system_sub",
                    req.getMoney(), result);
        }
        if (hasIntegral) {
            int result = req.getIntegralType() == 1
                    ? user.getIntegral() + req.getIntegral()
                    : user.getIntegral() - req.getIntegral();
            if (result < 0) {
                throw new CheckedException("扣减后积分不能为负数");
            }
            if (result > INTEGRAL_MAX) {
                throw new CheckedException("积分超出上限");
            }
            user.setIntegral(result);
            saveBill(id, "integral", req.getIntegralType() == 1 ? "system_add" : "system_sub",
                    new BigDecimal(req.getIntegral()), new BigDecimal(result));
        }
        super.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setSpread(Long id, UserSpreadReq req) {
        MallUser user = requireActiveUser(id);
        Long newParentId = req.getSpreadUid();
        if (newParentId.equals(id)) {
            throw new CheckedException("上级推广人不能是自己");
        }
        MallUser newParent = super.getById(newParentId);
        if (newParent == null) {
            throw new CheckedException("上级推广人不存在");
        }
        if (newParent.getSpreadUid() != null && newParent.getSpreadUid().equals(id)) {
            throw new CheckedException("不能形成推广关系环");
        }
        Long oldParentId = user.getSpreadUid();
        if (newParentId.equals(oldParentId)) {
            throw new CheckedException("上级推广人未变化");
        }
        user.setSpreadUid(newParentId);
        user.setSpreadTime(LocalDateTime.now());
        super.updateById(user);
        // 同步双方下级人数：旧上级 -1，新上级 +1
        if (oldParentId != null && oldParentId > 0) {
            changeSpreadCount(oldParentId, -1);
        }
        changeSpreadCount(newParentId, 1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearSpread(Long id) {
        MallUser user = requireActiveUser(id);
        Long oldParentId = user.getSpreadUid();
        if (oldParentId == null || oldParentId <= 0) {
            throw new CheckedException("该用户没有上级推广人");
        }
        user.setSpreadUid(0L);
        user.setSpreadTime(null);
        super.updateById(user);
        changeSpreadCount(oldParentId, -1);
    }

    @Override
    public MallUser infoById(Long id) {
        MallUser user = super.getById(id);
        if (user == null) {
            throw new CheckedException("用户不存在");
        }
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(Long userId, UserProfileReq req) {
        MallUser user = requireActiveUser(userId);
        if (req.getNickname() != null) {
            String nickname = req.getNickname().trim();
            if (nickname.isEmpty()) {
                throw new CheckedException("昵称不能为空");
            }
            user.setNickname(nickname);
        }
        if (req.getAvatar() != null) {
            user.setAvatar(req.getAvatar().trim());
        }
        if (req.getSex() != null) {
            if (req.getSex() < 0 || req.getSex() > 3) {
                throw new CheckedException("性别参数不正确");
            }
            user.setSex(req.getSex());
        }
        if (req.getBirthday() != null) {
            user.setBirthday(req.getBirthday().trim());
        }
        super.updateById(user);
    }

    // ==================== 用户分组 / 用户标签（单字段 CRUD，名称唯一） ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveGroup(UserGroupReq req) {
        checkGroupNameUnique(req.getGroupName(), null);
        MallUserGroup row = new MallUserGroup();
        row.setGroupName(req.getGroupName());
        groupMapper.insert(row);
        return row.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGroup(Long id, UserGroupReq req) {
        requireGroup(id);
        checkGroupNameUnique(req.getGroupName(), id);
        MallUserGroup row = new MallUserGroup();
        row.setId(id);
        row.setGroupName(req.getGroupName());
        groupMapper.updateById(row);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGroup(Long id) {
        requireGroup(id);
        groupMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveTag(UserTagReq req) {
        checkTagNameUnique(req.getName(), null);
        MallUserTag row = new MallUserTag();
        row.setName(req.getName());
        tagMapper.insert(row);
        return row.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTag(Long id, UserTagReq req) {
        requireTag(id);
        checkTagNameUnique(req.getName(), id);
        MallUserTag row = new MallUserTag();
        row.setId(id);
        row.setName(req.getName());
        tagMapper.updateById(row);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTag(Long id) {
        requireTag(id);
        tagMapper.deleteById(id);
    }

    private void checkGroupNameUnique(String groupName, Long excludeId) {
        long dup = groupMapper.selectCount(Wrappers.<MallUserGroup>lambdaQuery()
                .eq(MallUserGroup::getGroupName, groupName)
                .ne(excludeId != null, MallUserGroup::getId, excludeId));
        if (dup > 0) {
            throw new CheckedException("分组名称已存在");
        }
    }

    private void checkTagNameUnique(String name, Long excludeId) {
        long dup = tagMapper.selectCount(Wrappers.<MallUserTag>lambdaQuery()
                .eq(MallUserTag::getName, name)
                .ne(excludeId != null, MallUserTag::getId, excludeId));
        if (dup > 0) {
            throw new CheckedException("标签名称已存在");
        }
    }

    private void requireGroup(Long id) {
        if (groupMapper.selectById(id) == null) {
            throw new CheckedException("用户分组不存在");
        }
    }

    private void requireTag(Long id) {
        if (tagMapper.selectById(id) == null) {
            throw new CheckedException("用户标签不存在");
        }
    }

    @Override
    public IPage<MallUserBill> billPage(Page<MallUserBill> page, Long userId, String category) {
        LambdaQueryWrapper<MallUserBill> lqw = Wrappers.lambdaQuery();
        lqw.eq(MallUserBill::getUserId, userId);
        if (StringUtils.hasText(category)) {
            lqw.eq(MallUserBill::getCategory, category);
        }
        lqw.orderByDesc(MallUserBill::getId);
        return billMapper.selectPage(page, lqw);
    }

    private void saveBill(Long userId, String category, String type,
                          BigDecimal price, BigDecimal balance) {
        MallUserBill bill = new MallUserBill();
        bill.setUserId(userId);
        bill.setCategory(category);
        bill.setType(type);
        bill.setTitle("后台操作");
        bill.setPrice(price);
        bill.setBalance(balance);
        billMapper.insert(bill);
    }

    private void changeSpreadCount(Long userId, int delta) {
        MallUser parent = super.getById(userId);
        if (parent == null) {
            return;
        }
        int count = Math.max(0, (parent.getSpreadCount() == null ? 0 : parent.getSpreadCount()) + delta);
        MallUser update = new MallUser();
        update.setId(userId);
        update.setSpreadCount(count);
        super.updateById(update);
    }

    private MallUser requireActiveUser(Long id) {
        MallUser user = super.getById(id);
        if (user == null) {
            throw new CheckedException("用户不存在");
        }
        if (Boolean.TRUE.equals(user.getIsLogoff())) {
            throw new CheckedException("该用户已注销");
        }
        return user;
    }

    private UserVo toVo(MallUser user) {
        UserVo vo = new UserVo();
        org.springframework.beans.BeanUtils.copyProperties(user, vo);
        vo.setGroupName(resolveNames(user.getGroupId(), groupMapper, MallUserGroup::getGroupName, MallUserGroup::getId));
        vo.setTagName(resolveNames(user.getTagId(), tagMapper, MallUserTag::getName, MallUserTag::getId));
        if (user.getSpreadUid() != null && user.getSpreadUid() > 0) {
            MallUser spread = super.getById(user.getSpreadUid());
            vo.setSpreadNickname(spread == null ? "无" : spread.getNickname());
        } else {
            vo.setSpreadNickname("无");
        }
        com.bill.portal.mall.user.entity.MallUserLevel level =
                levelService.levelForGrowth(user.getGrowth() == null ? 0 : user.getGrowth());
        vo.setLevelName(level == null ? "" : level.getName());
        vo.setLevelDiscount(level == null ? 100 : level.getDiscount());
        return vo;
    }

    private String resolveNames(String idsCsv, MallUserGroupMapper mapper,
                                java.util.function.Function<MallUserGroup, String> nameGetter,
                                java.util.function.Function<MallUserGroup, Long> idGetter) {
        List<Long> ids = parseLongIds(idsCsv);
        if (ids.isEmpty()) {
            return "";
        }
        return mapper.selectBatchIds(ids).stream()
                .sorted(java.util.Comparator.comparing(g -> ids.indexOf(g.getId())))
                .map(nameGetter)
                .collect(Collectors.joining("、"));
    }

    private String resolveNames(String idsCsv, MallUserTagMapper mapper,
                                java.util.function.Function<MallUserTag, String> nameGetter,
                                java.util.function.Function<MallUserTag, Long> idGetter) {
        List<Long> ids = parseLongIds(idsCsv);
        if (ids.isEmpty()) {
            return "";
        }
        return mapper.selectBatchIds(ids).stream()
                .sorted(java.util.Comparator.comparing(t -> ids.indexOf(t.getId())))
                .map(nameGetter)
                .collect(Collectors.joining("、"));
    }

    private List<String> splitIds(String csv) {
        if (!StringUtils.hasText(csv)) {
            return Collections.emptyList();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toList();
    }

    private List<Long> parseLongIds(String csv) {
        try {
            return splitIds(csv).stream().map(Long::valueOf).toList();
        } catch (NumberFormatException e) {
            return Collections.emptyList();
        }
    }

    private String defaultNickname(String phone) {
        return "用户" + (StringUtils.hasText(phone) && phone.length() >= 4
                ? phone.substring(phone.length() - 4) : String.valueOf(System.currentTimeMillis() % 10000));
    }
}
