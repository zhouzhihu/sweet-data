package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.execute.IExecuteFactory;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ScriptMonitorMapper;
import com.egrand.sweetdata.web.mapper.ScriptRecordMapper;
import com.egrand.sweetdata.web.model.entity.Script;
import com.egrand.sweetdata.web.model.entity.ScriptMonitor;
import com.egrand.sweetdata.web.model.entity.ScriptRecord;
import com.egrand.sweetdata.web.service.ModelScriptService;
import com.egrand.sweetdata.web.service.ScriptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 模型脚本服务接口实现
 */
@Service
@Slf4j
public class ModelScriptServiceImpl implements ModelScriptService {

    @Autowired
    private ScriptService scriptService;

    @Autowired
    private IExecuteFactory executeFactory;

    @Autowired
    private ScriptMonitorMapper scriptMonitorMapper;

    @Autowired
    private ScriptRecordMapper scriptRecordMapper;

    @Override
    public Script getModelScript(EgdUser egdUser, String id, String modelScriptType) {
        return this.scriptService.getModelScript(egdUser, id, modelScriptType);
    }

    @Override
    public Boolean runModelScript(EgdUser egdUser, String id, String modelScriptType) {
        // 查询转换信息
        Script script = this.getModelScript(egdUser, id, modelScriptType);
        if (null == script)
            throw new SweetMessageException("未找到执行的脚本任务，执行错误！");
        ScriptMonitor kScriptMonitor = this.scriptMonitorMapper.selectBySid(script.getId());
        if (kScriptMonitor == null) {
            kScriptMonitor = new ScriptMonitor();
            kScriptMonitor.setId(StringUtil.generateUniqueId());
            kScriptMonitor.setMonitorFail(0);
            kScriptMonitor.setMonitorSuccess(0);
            kScriptMonitor.setMonitorScriptId(script.getId());
            kScriptMonitor.setAddTime(new Date());
            kScriptMonitor.setAddUser(egdUser.getId());
            kScriptMonitor.setEditTime(new Date());
            kScriptMonitor.setEditUser(egdUser.getId());
            scriptMonitorMapper.insert(kScriptMonitor);
        } else {
            kScriptMonitor.setEditTime(new Date());
            kScriptMonitor.setEditUser(egdUser.getId());
            scriptMonitorMapper.updateById(kScriptMonitor);
        }
        this.executeFactory.execute(script, new Date(), null);
        return true;
    }

    @Override
    public ScriptMonitor getModelScriptMonitor(EgdUser egdUser, String id, String modelScriptType) {
        // 查询转换信息
        Script script = this.getModelScript(egdUser, id, modelScriptType);
        if (null == script)
            return null;
        return this.scriptMonitorMapper.selectBySid(script.getId());
    }

    @Override
    public IPage<ScriptRecord> getPageByScriptId(EgdUser egdUser, String id, Page<ScriptRecord> page, String modelScriptType) {
        // 查询转换信息
        Script script = this.getModelScript(egdUser, id, modelScriptType);
        if (null == script)
            return null;
        ScriptRecord scriptRecord = new ScriptRecord();
        scriptRecord.setRecordScriptId(script.getId());
        return this.scriptRecordMapper.selectPageByScriptId(script.getId(), page);
    }
}
