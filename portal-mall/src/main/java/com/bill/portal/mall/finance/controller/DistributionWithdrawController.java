package com.bill.portal.mall.finance.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.common.core.model.R;
import com.bill.portal.mall.distribution.service.IMallDistributionService;
import com.bill.portal.mall.distribution.vo.DistributionConfigVo;
import com.bill.portal.mall.finance.entity.MallUserBrokerageRecord;
import com.bill.portal.mall.finance.entity.MallUserExtract;
import com.bill.portal.mall.finance.req.DistributionBindReq;
import com.bill.portal.mall.finance.req.WithdrawApplyReq;
import com.bill.portal.mall.finance.service.IMallBrokerageService;
import com.bill.portal.mall.finance.service.IMallUserExtractService;
import com.bill.portal.mall.finance.service.MallQrCodeService;
import com.bill.portal.mall.finance.vo.DistributionPosterVo;
import com.bill.portal.mall.finance.vo.DistributionTeamVo;
import com.bill.portal.mall.finance.vo.WithdrawConfigVo;
import com.bill.portal.mall.user.entity.MallUser;
import com.bill.portal.mall.user.mapper.MallUserMapper;
import com.bill.portal.mall.user.support.MallUserAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 分销提现与佣金（商城用户侧，mall-mini 令牌）
 */
@Tag(name = "商城-分销提现")
@Validated
@RestController
@RequestMapping("/mall/distribution")
@AllArgsConstructor
public class DistributionWithdrawController {

    private final IMallUserExtractService extractService;
    private final IMallBrokerageService brokerageService;
    private final MallUserMapper userMapper;
    private final IMallDistributionService distributionService;
    private final MallQrCodeService qrCodeService;

    @GetMapping("/withdraw/config")
    @SaCheckLogin
    @Operation(summary = "提现配置", description = "分销开关、可提现佣金、最低提现金额、可提现银行")
    public R<WithdrawConfigVo> config() {
        return R.success(extractService.config(MallUserAuth.currentUserId()));
    }

    @PostMapping("/withdraw")
    @SaCheckLogin
    @Operation(summary = "申请提现", description = "扣减可提现佣金并生成提现申请与佣金扣减流水")
    public R<String> apply(@Valid @RequestBody WithdrawApplyReq req) {
        return R.success(String.valueOf(extractService.apply(MallUserAuth.currentUserId(), req)));
    }

    @GetMapping("/withdraw/page")
    @SaCheckLogin
    @Operation(summary = "我的提现记录", description = "按申请时间倒序")
    public R<IPage<MallUserExtract>> withdrawPage(@ParameterObject Page<MallUserExtract> page) {
        Long userId = MallUserAuth.currentUserId();
        return R.success(extractService.page(page, Wrappers.<MallUserExtract>lambdaQuery()
                .eq(MallUserExtract::getUserId, userId)
                .orderByDesc(MallUserExtract::getId)));
    }

    @GetMapping("/brokerage/page")
    @SaCheckLogin
    @Operation(summary = "我的佣金明细", description = "按流水ID倒序")
    public R<IPage<MallUserBrokerageRecord>> brokeragePage(
            @ParameterObject Page<MallUserBrokerageRecord> page) {
        Long userId = MallUserAuth.currentUserId();
        brokerageService.thawDueForCurrentTenant();
        return R.success(brokerageService.userPage(userId, page));
    }

    @GetMapping("/team/page")
    @SaCheckLogin
    @Operation(summary = "我的团队（下级用户）", description = "按绑定推广关系时间倒序；手机号脱敏")
    public R<IPage<DistributionTeamVo>> teamPage(@ParameterObject Page<MallUser> page) {
        Long userId = MallUserAuth.currentUserId();
        IPage<MallUser> result = userMapper.selectPage(page, Wrappers.<MallUser>lambdaQuery()
                .eq(MallUser::getSpreadUid, userId)
                .orderByDesc(MallUser::getSpreadTime)
                .orderByDesc(MallUser::getId));
        Page<DistributionTeamVo> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<DistributionTeamVo> records = new ArrayList<>();
        for (MallUser user : result.getRecords()) {
            DistributionTeamVo vo = new DistributionTeamVo();
            vo.setId(user.getId());
            vo.setNickname(user.getNickname());
            vo.setAvatar(user.getAvatar());
            vo.setPhone(maskPhone(user.getPhone()));
            vo.setSpreadTime(user.getSpreadTime());
            vo.setCreateTime(user.getCreateTime());
            vo.setPayCount(user.getPayCount());
            vo.setIsPromoter(user.getIsPromoter());
            records.add(vo);
        }
        voPage.setRecords(records);
        return R.success(voPage);
    }

    @GetMapping("/poster")
    @SaCheckLogin
    @Operation(summary = "推广海报 / 分享信息")
    public R<DistributionPosterVo> poster() {
        Long userId = MallUserAuth.currentUserId();
        MallUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new CheckedException("用户不存在");
        }
        DistributionConfigVo config = distributionService.getConfig();
        long teamCount = userMapper.selectCount(Wrappers.<MallUser>lambdaQuery()
                .eq(MallUser::getSpreadUid, userId));
        DistributionPosterVo vo = new DistributionPosterVo();
        vo.setUserId(userId);
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setInviteCode("S" + userId);
        String nickname = StringUtils.hasText(user.getNickname()) ? user.getNickname() : "好友";
        vo.setShareTitle(nickname + " 邀请你一起逛逛商城");
        String sharePath = "/pages/index/index?spread_uid=" + userId;
        vo.setSharePath(sharePath);
        vo.setPosterTip("扫码或打开小程序即可领取好物优惠");
        vo.setTeamCount(teamCount);
        vo.setBrokeragePrice(user.getBrokeragePrice());
        vo.setBrokerageEnabled(config.getBrokerageFuncStatus());
        vo.setQrcodeContent(sharePath);
        vo.setQrcode(qrCodeService.toDataUrl(sharePath, 360));
        return R.success(vo);
    }

    @PostMapping("/bind")
    @SaCheckLogin
    @Transactional(rollbackFor = Exception.class)
    @Operation(summary = "绑定推广关系", description = "当前用户首次进入分享链接时绑定上级；已绑定则忽略")
    public R<Boolean> bind(@RequestBody DistributionBindReq req) {
        Long userId = MallUserAuth.currentUserId();
        MallUser current = userMapper.selectById(userId);
        if (current == null) {
            throw new CheckedException("用户不存在");
        }
        if (current.getSpreadUid() != null && current.getSpreadUid() > 0) {
            return R.success(true);
        }
        Long targetId = req.getSpreadUid();
        if (targetId == null && StringUtils.hasText(req.getInviteCode())) {
            String digits = req.getInviteCode().replaceAll("[^0-9]", "");
            if (StringUtils.hasText(digits)) {
                try {
                    targetId = Long.valueOf(digits);
                } catch (NumberFormatException e) {
                    targetId = null;
                }
            }
        }
        if (targetId == null || targetId <= 0) {
            throw new CheckedException("邀请码无效");
        }
        if (targetId.equals(userId)) {
            throw new CheckedException("不能绑定自己为推广人");
        }
        MallUser target = userMapper.selectById(targetId);
        if (target == null || !Boolean.TRUE.equals(target.getStatus())
                || Boolean.TRUE.equals(target.getIsLogoff())) {
            throw new CheckedException("推广人不存在");
        }
        int rows = userMapper.update(null, Wrappers.<MallUser>lambdaUpdate()
                .set(MallUser::getSpreadUid, targetId)
                .set(MallUser::getSpreadTime, LocalDateTime.now())
                .eq(MallUser::getId, userId)
                .and(w -> w.isNull(MallUser::getSpreadUid).or().eq(MallUser::getSpreadUid, 0)));
        if (rows > 0) {
            userMapper.update(null, Wrappers.<MallUser>lambdaUpdate()
                    .setSql("spread_count = IFNULL(spread_count, 0) + 1")
                    .eq(MallUser::getId, targetId));
        }
        return R.success(true);
    }

    private String maskPhone(String phone) {
        if (!StringUtils.hasText(phone) || phone.length() < 7) {
            return "";
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
