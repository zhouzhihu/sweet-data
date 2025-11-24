package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.utils.ObjectUtil;
import com.egrand.sweetdata.web.mapper.ScriptMonitorMapper;
import com.egrand.sweetdata.web.model.entity.ScriptMonitor;
import com.egrand.sweetdata.web.service.ScriptMonitorService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 脚本任务执行监控Service实现
 */
@Service
public class ScriptMonitorServiceImpl extends ServiceImpl<ScriptMonitorMapper, ScriptMonitor> implements ScriptMonitorService {

    @Autowired
    ScriptMonitorMapper scriptMonitorMapper;

    public void updateMonitor(ScriptMonitor scriptMonitor, boolean success) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("MONITOR_SCRIPT_ID", scriptMonitor.getMonitorScriptId());
        ScriptMonitor kScriptMonitor = scriptMonitorMapper.selectOne(queryWrapper);
        kScriptMonitor.setLastExecuteTime(scriptMonitor.getLastExecuteTime());
        kScriptMonitor.setNextExecuteTime(scriptMonitor.getNextExecuteTime());
        if (kScriptMonitor == null) {
            throw new SweetMessageException("当前脚本对应的监控对象不存在");
        } else {
            if (success) {
                kScriptMonitor.setMonitorSuccess(kScriptMonitor.getMonitorSuccess()+1);
                kScriptMonitor.setLastSuccessTime(scriptMonitor.getLastExecuteTime());
            } else {
                kScriptMonitor.setMonitorFail(kScriptMonitor.getMonitorFail()+1);
            }
            scriptMonitorMapper.updateById(kScriptMonitor);
        }
    }

    @Override
    public PageInfo<ScriptMonitor> findListByPage(ScriptMonitor kScriptMonitor, Integer page, Integer rows) {
        if(null != kScriptMonitor){
            if (ObjectUtil.isEmpty(kScriptMonitor.getCategoryId())){
                kScriptMonitor.setCategoryId(null);
            }
            if (ObjectUtil.isEmpty(kScriptMonitor.getMonitorStatus())){
                kScriptMonitor.setMonitorStatus(null);
            }
        }
        PageHelper.startPage(page,rows);
        List<ScriptMonitor> scriptMonitors = scriptMonitorMapper.selectAll(kScriptMonitor);
        PageInfo<ScriptMonitor> pageInfo = new PageInfo<>(scriptMonitors);
        return pageInfo;
    }
    @Override
     public Map countTrans() {
        return scriptMonitorMapper.countTrans();
    }
}
