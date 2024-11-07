package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.Script;
import com.egrand.sweetdata.web.model.entity.ScriptMonitor;
import com.egrand.sweetdata.web.model.entity.ScriptRecord;

/**
 * 模型脚本服务接口
 */
public interface ModelScriptService {

    /**
     * 获取模型运行状态
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 模型运行状态
     */
    Script getModelScript(EgdUser egdUser, String id);

    /**
     * 运行一次模型
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 是否成功
     */
    Boolean runModelScript(EgdUser egdUser, String id);

    /**
     * 获取模型运行情况
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 模型脚本运行情况
     */
    ScriptMonitor getModelScriptMonitor(EgdUser egdUser, String id);

    /**
     * 获取模型运行情况记录
     * @param egdUser 当前用户
     * @param id 模型ID
     * @param page 分页信息
     * @return 模型运行情况记录
     */
    IPage<ScriptRecord> getPageByScriptId(EgdUser egdUser, String id, Page<ScriptRecord> page);
}
