package com.bill.portal.scrm.script.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bill.portal.scrm.script.entity.WxScript;
import com.bill.portal.scrm.script.req.WxScriptPageQuery;
import com.bill.portal.scrm.script.req.WxScriptSaveReq;
import com.bill.portal.scrm.script.vo.WxScriptVo;

/**
 * 话术 Service
 */
public interface IWxScriptService extends IService<WxScript> {

    /**
     * 分页查询（groupId/keyword 可选过滤），按 sort 升序
     */
    IPage<WxScriptVo> page(Page<WxScript> page, WxScriptPageQuery query);

    /**
     * 详情（含分组名称）
     */
    WxScriptVo detail(String corpId, Long id);

    /**
     * 新建话术，返回话术ID
     */
    Long create(WxScriptSaveReq req);

    /**
     * 修改话术（content 整体覆盖）
     */
    void updateScript(WxScriptSaveReq req);

    /**
     * 删除话术
     */
    void deleteScript(String corpId, Long id);
}
