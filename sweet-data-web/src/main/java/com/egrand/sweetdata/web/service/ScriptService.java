package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.Script;
import com.github.pagehelper.PageInfo;
import java.util.List;
import java.util.Map;

/**
 * 脚本任务Service
 */
public interface ScriptService extends IService<Script> {

    /**
     * 获取Script脚本分页
     * @param script 分页查询参数
     * @param page 页码
     * @param rows 行数
     * @return
     */
    PageInfo<Script> findScriptListByPage(Script script, Integer page, Integer rows);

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
     * @param quartzId 定时策略ID
     * @param runLogLevel 运行日志级别
     * @param scriptParams 运行参数
     * @return 是否成功
     */
    Script addModelScript(EgdUser egdUser, String modelId, String modelScriptType, String repId, String scriptId,
                          String scriptName, String scriptType, String scriptPath,
                          String quartzId, String runLogLevel, Map<String, String> scriptParams);

    /**
     * 删除模型脚本任务
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @param modelScriptType 数据模型脚本类型(update:更新脚本;validate:校验脚本)
     */
    void delModelScript(EgdUser egdUser, String modelId, String modelScriptType) throws Exception;

    /**
     * 获取模型脚本任务
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @param modelScriptType 数据模型脚本类型(update:更新脚本;validate:校验脚本)
     * @return 模型脚本任务
     */
    Script getModelScript(EgdUser egdUser, String modelId, String modelScriptType);

    /**
     * 系统重启后，检查正在运行中的任务，添加至Quartz
     */
    void initScriptJob();

    /**
     * 启动所有Script脚本
     * @param egdUser 当前用户
     */
    void startAllScript(EgdUser egdUser);

    /**
     * 启动脚本一次
     * @param egdUser 当前用户
     * @param id
     */
    void startScriptOnce(EgdUser egdUser, String id);

    /**
     * 启动单个Script脚本
     * @param egdUser 当前用户
     * @param id 脚本ID
     */
    void startScript(EgdUser egdUser, String id);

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
    void stopScript(EgdUser egdUser, String id);

    /**
     * 根据ID获取Script脚本信息
     * @param id 脚本ID
     * @return
     */
    Script getById(String id);

    /**
     * 获取Script脚本总数
     * @return
     */
    List<Script> taskCount();
}
