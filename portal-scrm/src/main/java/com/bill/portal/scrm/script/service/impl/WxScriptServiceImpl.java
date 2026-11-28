package com.bill.portal.scrm.script.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.scrm.script.entity.WxScript;
import com.bill.portal.scrm.script.entity.WxScriptGroup;
import com.bill.portal.scrm.script.mapper.WxScriptGroupMapper;
import com.bill.portal.scrm.script.mapper.WxScriptMapper;
import com.bill.portal.scrm.script.req.WxScriptPageQuery;
import com.bill.portal.scrm.script.req.WxScriptSaveReq;
import com.bill.portal.scrm.script.service.IWxScriptService;
import com.bill.portal.scrm.script.vo.WxScriptVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 话术 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WxScriptServiceImpl extends ServiceImpl<WxScriptMapper, WxScript> implements IWxScriptService {

    private final WxScriptGroupMapper wxScriptGroupMapper;

    @Override
    public IPage<WxScriptVo> page(Page<WxScript> page, WxScriptPageQuery query) {
        // keyword 同时匹配标题与内容 JSON 中的文本段
        IPage<WxScript> result = super.page(page, Wrappers.<WxScript>lambdaQuery()
                .eq(WxScript::getCorpId, query.getCorpId())
                .eq(query.getGroupId() != null, WxScript::getGroupId, query.getGroupId())
                .and(StringUtils.hasText(query.getKeyword()), w -> w.like(WxScript::getTitle, query.getKeyword())
                        .or()
                        .like(WxScript::getContent, query.getKeyword()))
                .orderByAsc(WxScript::getSort)
                .orderByDesc(WxScript::getCreateTime));
        if (CollUtil.isEmpty(result.getRecords())) {
            return result.convert(this::toVo);
        }

        // 批量查分组名，避免逐行查询
        List<Long> groupIds = result.getRecords().stream().map(WxScript::getGroupId).distinct().toList();
        Map<Long, String> groupNameMap = wxScriptGroupMapper.selectBatchIds(groupIds).stream()
                .collect(Collectors.toMap(WxScriptGroup::getId, WxScriptGroup::getGroupName));
        return result.convert(script -> {
            WxScriptVo vo = toVo(script);
            vo.setGroupName(groupNameMap.get(script.getGroupId()));
            return vo;
        });
    }

    @Override
    public WxScriptVo detail(String corpId, Long id) {
        WxScript script = super.getById(id);
        if (script == null || !script.getCorpId().equals(corpId)) {
            throw new CheckedException("话术不存在");
        }
        return toVo(script);
    }

    @Override
    public Long create(WxScriptSaveReq req) {
        checkGroupExists(req.getCorpId(), req.getGroupId());
        WxScript script = new WxScript();
        script.setCorpId(req.getCorpId());
        script.setGroupId(req.getGroupId());
        script.setTitle(req.getTitle());
        script.setContent(req.getContent());
        script.setSort(req.getSort());
        super.save(script);
        return script.getId();
    }

    @Override
    public void updateScript(WxScriptSaveReq req) {
        WxScript script = super.getById(req.getId());
        if (script == null || !script.getCorpId().equals(req.getCorpId())) {
            throw new CheckedException("话术不存在");
        }
        checkGroupExists(req.getCorpId(), req.getGroupId());
        script.setGroupId(req.getGroupId());
        script.setTitle(req.getTitle());
        // content 多段整体覆盖
        script.setContent(req.getContent());
        if (req.getSort() != null) {
            script.setSort(req.getSort());
        }
        super.updateById(script);
    }

    @Override
    public void deleteScript(String corpId, Long id) {
        WxScript script = super.getById(id);
        if (script == null || !script.getCorpId().equals(corpId)) {
            throw new CheckedException("话术不存在");
        }
        super.removeById(id);
    }

    private void checkGroupExists(String corpId, Long groupId) {
        WxScriptGroup group = wxScriptGroupMapper.selectById(groupId);
        if (group == null || !group.getCorpId().equals(corpId)) {
            throw new CheckedException("分组不存在");
        }
    }

    private WxScriptVo toVo(WxScript script) {
        WxScriptVo vo = new WxScriptVo();
        vo.setId(String.valueOf(script.getId()));
        vo.setGroupId(String.valueOf(script.getGroupId()));
        vo.setTitle(script.getTitle());
        vo.setContent(script.getContent());
        vo.setSort(script.getSort());
        vo.setCreateTime(script.getCreateTime());
        return vo;
    }
}
