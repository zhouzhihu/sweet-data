package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.web.model.entity.Script;
import com.github.pagehelper.PageInfo;
import java.util.List;

/**
 * Script脚本Service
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
     * 系统重启后，检查正在运行中的任务，添加至Quartz
     */
    void initScriptJob();

    /**
     * 启动所有Script脚本
     */
    void startAllScript();

    /**
     * 启动脚本一次
     * @param id
     */
    void startScriptOnce(String id);

    /**
     * 启动单个Script脚本
     * @param id 脚本ID
     */
    void startScript(String id);

    /**
     * 停止所有Script脚本
     */
    void stopAllScript();

    /**
     * 停止单个Script脚本
     * @param id
     */
    void stopScript(String id);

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
