package com.bill.portal.scrm.script.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.scrm.script.entity.WxScript;
import com.bill.portal.scrm.script.entity.WxScriptGroup;
import com.bill.portal.scrm.script.mapper.WxScriptGroupMapper;
import com.bill.portal.scrm.script.mapper.WxScriptMapper;
import com.bill.portal.scrm.script.req.WxScriptGroupSaveReq;
import com.bill.portal.scrm.script.service.IWxScriptGroupService;
import com.bill.portal.scrm.script.vo.WxScriptGroupVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 话术分组 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WxScriptGroupServiceImpl extends ServiceImpl<WxScriptGroupMapper, WxScriptGroup>
        implements IWxScriptGroupService {

    private final WxScriptMapper wxScriptMapper;

    @Override
    public List<WxScriptGroupVo> listWithCount(String corpId) {
        // 分组按 sort 升序
        List<WxScriptGroup> groupList = super.list(Wrappers.<WxScriptGroup>lambdaQuery()
                .eq(WxScriptGroup::getCorpId, corpId)
                .orderByAsc(WxScriptGroup::getSort));
        if (CollUtil.isEmpty(groupList)) {
            return List.of();
        }

        // 一次查询统计各组话术数量，groupingBy 组装（参照 tag 模块）
        List<Long> groupIds = groupList.stream().map(WxScriptGroup::getId).toList();
        List<WxScript> scripts = wxScriptMapper.selectList(Wrappers.<WxScript>lambdaQuery()
                .in(WxScript::getGroupId, groupIds)
                .select(WxScript::getId, WxScript::getGroupId));
        Map<Long, Long> countMap = scripts.stream()
                .collect(Collectors.groupingBy(WxScript::getGroupId, Collectors.counting()));

        return groupList.stream().map(group -> {
            WxScriptGroupVo vo = new WxScriptGroupVo();
            vo.setId(String.valueOf(group.getId()));
            vo.setGroupName(group.getGroupName());
            vo.setSort(group.getSort());
            vo.setScriptCount(countMap.getOrDefault(group.getId(), 0L));
            return vo;
        }).toList();
    }

    @Override
    public Long createGroup(WxScriptGroupSaveReq req) {
        WxScriptGroup group = new WxScriptGroup();
        group.setCorpId(req.getCorpId());
        group.setGroupName(req.getGroupName());
        group.setSort(req.getSort());
        super.save(group);
        return group.getId();
    }

    @Override
    public void updateGroup(WxScriptGroupSaveReq req) {
        WxScriptGroup group = super.getById(req.getId());
        if (group == null) {
            throw new CheckedException("分组不存在");
        }
        group.setGroupName(req.getGroupName());
        if (req.getSort() != null) {
            group.setSort(req.getSort());
        }
        super.updateById(group);
    }

    @Override
    public void deleteGroup(String corpId, Long id) {
        long count = wxScriptMapper.selectCount(Wrappers.<WxScript>lambdaQuery()
                .eq(WxScript::getCorpId, corpId)
                .eq(WxScript::getGroupId, id));
        if (count > 0) {
            throw new CheckedException("分组内仍有话术，无法删除");
        }
        super.removeById(id);
    }
}
