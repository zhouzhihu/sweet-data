package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.web.model.entity.ScriptMonitor;
import com.github.pagehelper.PageInfo;

import java.util.Map;

/**
 * 脚本任务执行监控Service
 */
public interface ScriptMonitorService extends IService<ScriptMonitor> {
    /**
     * 更新脚本任务执行监控信息
     * @param scriptMonitor 监控信息
     * @param success 是否成功
     */
    void updateMonitor(ScriptMonitor scriptMonitor, boolean success);

    /**
     * 获取脚本任务执行监控分页信息
     * @param kScriptMonitor 搜索条件
     * @param page 页码
     * @param rows 每页记录数
     * @return
     */
    PageInfo<ScriptMonitor> findListByPage(ScriptMonitor kScriptMonitor, Integer page, Integer rows);

    /**
     * 计算监控个数
     * @return
     */
    Map countTrans();

}
