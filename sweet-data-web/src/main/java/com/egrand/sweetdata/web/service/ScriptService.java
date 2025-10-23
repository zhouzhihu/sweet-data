package com.egrand.sweetdata.web.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.Script;
import com.egrand.sweetdata.web.model.entity.ScriptMonitor;
import java.util.Map;

/**
 * 脚本任务Service
 */
public interface ScriptService extends IService<Script> {

    /**
     * 保存模型脚本任务
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @param modelScriptType 数据模型脚本类型(update:更新脚本;validate:校验脚本)
     * @param repId 资源库ID
     * @param scriptId 脚本ID
     * @param scriptName 脚本名称
     * @param scriptType 脚本类型(0:作业;1:转换)
     * @param scriptPath 脚本路径
     * @param scriptExtendedSetting 脚本扩展配置
     * @param quartzId 定时策略ID
     * @param quartzCron 定时表达式
     * @param runLogLevel 运行日志级别
     * @param scriptParams 运行参数
     * @return 是否成功
     */
    Script addModelScript(EgdUser egdUser, Long modelId, String modelScriptType, Long repId, String scriptId,
                          String scriptName, String scriptType, String scriptPath, JSONObject scriptExtendedSetting,
                          Long quartzId, String quartzCron, String runLogLevel, Map<String, String> scriptParams);

    /**
     * 删除模型脚本任务
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @param modelScriptType 数据模型脚本类型(update:更新脚本;validate:校验脚本)
     */
    void delModelScript(EgdUser egdUser, Long modelId, String modelScriptType) throws Exception;

    /**
     * 获取模型脚本任务
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @param modelScriptType 数据模型脚本类型(update:更新脚本;validate:校验脚本)
     * @return 模型脚本任务
     */
    Script getModelScript(EgdUser egdUser, Long modelId, String modelScriptType);

    /**
     * 获取模型运行参数
     * @param egdUser 当前用户
     * @param script 运行脚本
     * @return
     */
    Map<String, String> getModelRunArg(EgdUser egdUser, Script script);

    /**
     * 获取模型运行监控
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @param modelScriptType 数据模型脚本类型(update:更新脚本;validate:校验脚本)
     * @return
     */
    ScriptMonitor getModelScriptMonitor(EgdUser egdUser, Long modelId, String modelScriptType);

    /**
     * 系统重启后，检查正在运行中的任务，添加至Quartz
     */
    void initScriptJob();

    /**
     * 停止所有Script脚本
     * @param egdUser 当前用户
     */
    void stopAllScript(EgdUser egdUser);

    /**
     * 停止单个Script脚本
     * @param egdUser 当前用户
     * @param id
     */
    void stopScript(EgdUser egdUser, Long id);
}
