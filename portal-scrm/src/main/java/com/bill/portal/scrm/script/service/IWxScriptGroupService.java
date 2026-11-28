package com.bill.portal.scrm.script.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.scrm.script.entity.WxScriptGroup;
import com.bill.portal.scrm.script.req.WxScriptGroupSaveReq;
import com.bill.portal.scrm.script.vo.WxScriptGroupVo;

import java.util.List;

/**
 * 话术分组 Service
 */
public interface IWxScriptGroupService extends IService<WxScriptGroup> {

    /**
     * 分组列表（升序），附每组话术数量
     */
    List<WxScriptGroupVo> listWithCount(String corpId);

    /**
     * 新建分组，返回分组ID
     */
    Long createGroup(WxScriptGroupSaveReq req);

    /**
     * 修改分组
     */
    void updateGroup(WxScriptGroupSaveReq req);

    /**
     * 删除分组（组内仍有话术时拒绝）
     */
    void deleteGroup(String corpId, Long id);
}
