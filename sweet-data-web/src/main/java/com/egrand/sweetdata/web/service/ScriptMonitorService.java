package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.web.model.entity.ScriptMonitor;
import com.github.pagehelper.PageInfo;

import java.util.Map;

public interface ScriptMonitorService extends IService<ScriptMonitor> {
    void updateMonitor(ScriptMonitor scriptMonitor, boolean success);
    PageInfo<ScriptMonitor> findListByPage(ScriptMonitor kScriptMonitor, Integer page, Integer rows);
    Map countTrans();

}
