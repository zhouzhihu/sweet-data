package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.web.model.entity.ScriptRunPolicy;

/**
 * 脚本运行策略Service接口
 */
public interface ScriptRunPolicyService extends IService<ScriptRunPolicy> {
    /**
     * 根据脚本ID获取运行策略
     * @param scriptId 脚本ID
     * @return
     */
    ScriptRunPolicy loadByScriptId(String scriptId);

    /**
     * 根据模型ID加载运行策略
     * @param modelId 模型ID
     * @return
     */
    ScriptRunPolicy loadByModelId(String modelId);
}
