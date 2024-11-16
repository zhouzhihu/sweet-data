package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.enums.GlobalStatusEnum;
import com.egrand.sweetdata.core.enums.RunStatusEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.execute.IExecuteFactory;
import com.egrand.sweetdata.core.provider.execute.enums.RunTypeEnum;
import com.egrand.sweetdata.core.provider.script.ScriptProviderService;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.web.mapper.QuartzMapper;
import com.egrand.sweetdata.web.mapper.RepositoryMapper;
import com.egrand.sweetdata.web.mapper.ScriptMapper;
import com.egrand.sweetdata.web.mapper.ScriptMonitorMapper;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.*;
import com.egrand.sweetdata.web.service.ScriptService;
import com.egrand.sweetdata.web.service.schedule.ScriptSchedulerFactory;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 脚本任务Service实现
 */
@Service
@Slf4j
public class ScriptServiceImpl extends ServiceImpl<ScriptMapper, Script> implements ScriptService {

    @Autowired
    ScriptMapper scriptMapper;

    @Autowired
    QuartzMapper quartzMapper;

    @Autowired
    RepositoryMapper repositoryMapper;

    @Autowired
    ScriptMonitorMapper kScriptMonitorMapper;

    @Autowired
    IExecuteFactory executeFactory;

    @Autowired
    ScriptSchedulerFactory scriptSchedulerFactory;

    @Autowired
    private ScriptProviderService scriptProviderService;

    @Override
    public PageInfo<Script> findScriptListByPage(Script script, Integer page, Integer rows) {
        if (script.getCategoryId().equals("")) {
            script.setCategoryId(null);
        }
        PageHelper.startPage(page, rows);
        List<Script> scriptList = scriptMapper.selectAll(script);
        PageInfo<Script> pageInfo = new PageInfo<>(scriptList);
        return pageInfo;
    }

    @Override
    public Script addModelScript(EgdUser egdUser, String modelId, String modelScriptType, String repId, String scriptId,
                                  String scriptName, String scriptType, String scriptPath,
                                  String quartzId, String runLogLevel, Map<String, String> scriptParams) {
        Script script = new Script();
        script.setId(StringUtil.generateUniqueId());
        if (StrUtil.isNotEmpty(quartzId)) {
            script.setScriptStatus(RunStatusEnum.RUN.getCode());
            script.setScriptQuartz(quartzId);
        } else {
            script.setScriptStatus(RunStatusEnum.STOP.getCode());
        }
        script.setModelId(modelId);
        script.setModelScriptType(modelScriptType);
        script.setExecuteType(RunTypeEnum.REP.getCode());
        script.setScriptRepositoryId(repId);
        script.setScriptType(scriptType);
        script.setScriptId(scriptId);
        script.setScriptName(scriptName);
        script.setScriptPath(scriptPath);
        script.setScriptLogLevel(runLogLevel);
        script.setAddTime(new Date());
        script.setAddUser(egdUser.getId());
        script.setEditTime(new Date());
        script.setEditUser(egdUser.getId());
        script.setScriptParams(JSONUtil.toJsonStr(scriptParams));
        this.scriptMapper.insert(script);
        return script;
    }

    @Override
    public void delModelScript(EgdUser egdUser, String modelId, String modelScriptType) throws Exception {
        Script script = this.getModelScript(egdUser, modelId, modelScriptType);
        if (null == script)
            return;
        // 删除资源库脚本
        this.scriptProviderService.delete(script.getScriptRepositoryId(), script.getScriptId(), script.getScriptType());
        // TODO 删除监控记录
        // TODO 删除执行记录
        // 移除周期性任务
        if (StrUtil.isNotEmpty(script.getScriptQuartz()))
            this.scriptSchedulerFactory.removeJob(script);
        QueryWrapper<Script> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        queryWrapper.eq("model_script_type", modelScriptType);
        this.baseMapper.delete(queryWrapper);
    }

    @Override
    public Script getModelScript(EgdUser egdUser, String modelId, String modelScriptType) {
        QueryWrapper<Script> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        queryWrapper.eq("model_script_type", modelScriptType);
        return this.baseMapper.selectOne(queryWrapper);
    }

    @Override
    public Script getById(String id) {
        return scriptMapper.selectById(id);
    }

    @Override
    public List<Script> taskCount() {
        return scriptMapper.taskCount();
    }

    @Override
    public void initScriptJob() {
        log.info("系统重启，检查需要执行的任务，并启动。");
        QueryWrapper<Script> qw = new QueryWrapper();
        qw.eq("SCRIPT_STATUS", "1");
        List<Script> list = this.list(qw);
        list.forEach(script -> {
            // 查询定时策略
            Quartz quartz = quartzMapper.selectById(script.getScriptQuartz());
            if (quartz != null) {
                if (StringUtil.hasText(quartz.getQuartzCron())) {
                    // 添加定时任务
                    this.scriptSchedulerFactory.addCronJob(script, quartz.getQuartzCron());
                }
            }
        });
    }

    /**
     * 启动所有任务
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void startAllScript(EgdUser egdUser) {
        List<Script> scriptList = scriptMapper.selectList(new QueryWrapper<>());
        scriptList.forEach((script) -> startScript(egdUser, script.getId()));
    }

    @Override
    public void startScriptOnce(EgdUser egdUser, String id) {
        // 查询转换信息
        Script script = scriptMapper.selectById(id);
        ScriptMonitor kScriptMonitor = kScriptMonitorMapper.selectBySid(script.getId());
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
            kScriptMonitorMapper.insert(kScriptMonitor);
        } else {
            kScriptMonitor.setEditTime(new Date());
            kScriptMonitor.setEditUser(egdUser.getId());
            kScriptMonitorMapper.updateById(kScriptMonitor);
        }
        this.executeFactory.execute(script, new Date(), null);
    }

    /**
     * 根据ID启动任务
     *
     * @param id
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void startScript(EgdUser egdUser, String id) {
        // 查询转换信息
        Script script = scriptMapper.selectById(id);
        if (script == null) {
            throw new SweetMessageException("当前脚本不存在");
        }
        // 查询定时策略
        String cron = "";
        Quartz kQuartz = quartzMapper.selectById(script.getScriptQuartz());
        if (kQuartz != null) {
            cron = kQuartz.getQuartzCron();
        }
        // 修改监控状态
        updateScriptMonitorStatus(egdUser, script.getId(), RunStatusEnum.RUN);
        // 修改转换状态
        script.setScriptStatus(RunStatusEnum.RUN.getCode());
        scriptMapper.updateById(script);
        // 根据定时策略添加任务
        if (StringUtil.hasText(cron)) {
            this.scriptSchedulerFactory.addCronJob(script, cron);
        } else {
            this.executeFactory.execute(script, new Date(), null);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void stopAllScript(EgdUser egdUser) {
        List<Script> scriptList = scriptMapper.selectList(new QueryWrapper<>());
        scriptList.forEach((script) -> stopScript(egdUser, script.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void stopScript(EgdUser egdUser, String id) {
        // 查询作业信息
        Script script = scriptMapper.selectById(id);
        if (script == null) {
            throw new SweetMessageException(GlobalStatusEnum.KETTLE_ERROR, "当前作业不存在");
        }
        // 已经关闭的任务不在处理
        if (RunStatusEnum.STOP.getCode().equals(script.getScriptStatus())) {
            return;
        }

        // 修改监控状态
        updateScriptMonitorStatus(egdUser, script.getId(), RunStatusEnum.STOP);

        // 修改作业状态
        script.setScriptStatus(RunStatusEnum.STOP.getCode());
        scriptMapper.updateById(script);

        // 关闭定时任务
        this.scriptSchedulerFactory.removeJob(script);
    }

    /**
     * 修改监控信息状态
     *
     * @param scriptId   脚本ID
     * @param statusEnum 状态枚举
     */
    private void updateScriptMonitorStatus(EgdUser egdUser, String scriptId, RunStatusEnum statusEnum) {
        ScriptMonitor kScriptMonitor = kScriptMonitorMapper.selectBySid(scriptId);
        if (kScriptMonitor == null) {
            kScriptMonitor = new ScriptMonitor();
            kScriptMonitor.setId(StringUtil.generateUniqueId());
            kScriptMonitor.setMonitorFail(0);
            kScriptMonitor.setMonitorSuccess(0);
            kScriptMonitor.setMonitorScriptId(scriptId);
            kScriptMonitor.setRunStatus(System.currentTimeMillis() + "-");
            kScriptMonitor.setMonitorStatus(statusEnum.getCode());
            kScriptMonitor.setAddTime(new Date());
            kScriptMonitor.setAddUser(egdUser.getId());
            kScriptMonitor.setEditTime(new Date());
            kScriptMonitor.setEditUser(egdUser.getId());
            kScriptMonitorMapper.insert(kScriptMonitor);
        } else {
            switch (statusEnum) {
                case RUN:
                    String runStatus = kScriptMonitor.getRunStatus();
                    if (StrUtil.isEmpty(runStatus)) {
                        kScriptMonitor.setRunStatus(System.currentTimeMillis() + "-");
                    } else {
                        if (runStatus.endsWith("-")) {
                            runStatus = runStatus.concat(String.valueOf(System.currentTimeMillis()));
                        }
                        kScriptMonitor.setRunStatus(runStatus.concat(",").concat(System.currentTimeMillis() + "-"));
                    }
                    break;
                case STOP:
                    kScriptMonitor.setRunStatus(kScriptMonitor.getRunStatus().concat(String.valueOf(System.currentTimeMillis())));
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + statusEnum);
            }
            kScriptMonitor.setMonitorStatus(statusEnum.getCode());
            kScriptMonitor.setEditTime(new Date());
            kScriptMonitor.setEditUser(egdUser.getId());
            kScriptMonitorMapper.updateById(kScriptMonitor);
        }
    }
}
