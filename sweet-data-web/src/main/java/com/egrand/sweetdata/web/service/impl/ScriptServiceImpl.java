package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.enums.GlobalStatusEnum;
import com.egrand.sweetdata.core.enums.RunStatusEnum;
import com.egrand.sweetdata.core.enums.ScriptTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.script.IExecuteFactory;
import com.egrand.sweetdata.web.service.quartz.QuartzManage;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.core.config.SweetKettleProperties;
import com.egrand.sweetdata.web.mapper.QuartzMapper;
import com.egrand.sweetdata.web.mapper.RepositoryMapper;
import com.egrand.sweetdata.web.mapper.ScriptMapper;
import com.egrand.sweetdata.web.mapper.ScriptMonitorMapper;
import com.egrand.sweetdata.web.service.quartz.QuartzDTO;
import com.egrand.sweetdata.web.model.entity.Quartz;
import com.egrand.sweetdata.web.model.entity.Script;
import com.egrand.sweetdata.web.model.entity.ScriptMonitor;
import com.egrand.sweetdata.web.service.quartz.ScriptQuartz;
import com.egrand.sweetdata.web.service.ScriptService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.ImmutableMap;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobDataMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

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
    SweetKettleProperties sweetKettleProperties;

    @Autowired
    IExecuteFactory executeFactory;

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
    public Script getById(String id) {
        return scriptMapper.selectById(id);
    }

    @Override
    public List<Script> taskCount() {
        return scriptMapper.taskCount();
    }

    /**
     * 启动所有任务
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void startAllScript() {
        List<Script> scriptList = scriptMapper.selectList(new QueryWrapper<>());
        scriptList.forEach((script) -> startScript(script.getId()));
    }

    @Override
    public void startScriptOnce(String id) {
        // 查询转换信息
        Script script = scriptMapper.selectById(id);
        this.executeFactory.execute(script, new Date(), null);
    }

    /**
     * 根据ID启动任务
     *
     * @param id
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void startScript(String id) {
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
        updateScriptMonitorStatus(script.getId(), RunStatusEnum.RUN);
        // 修改转换状态
        script.setScriptStatus(RunStatusEnum.RUN.getCode());
        scriptMapper.updateById(script);
        // 根据定时策略添加任务
        if (StringUtil.hasText(cron)) {
            // 获取定时任务需要的参数
            QuartzDTO quartzDTO = getQuartzDTO(script, cron);
            // 添加定时任务
            QuartzManage.addCronJob(quartzDTO);
        } else {
            this.executeFactory.execute(script, new Date(), null);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void stopAllScript() {
        List<Script> scriptList = scriptMapper.selectList(new QueryWrapper<>());
        scriptList.forEach((script) -> stopScript(script.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void stopScript(String id) {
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
        updateScriptMonitorStatus(script.getId(), RunStatusEnum.STOP);

        // 修改作业状态
        script.setScriptStatus(RunStatusEnum.STOP.getCode());
        scriptMapper.updateById(script);

        // 关闭定时任务
        QuartzManage.removeJob(getQuartzDTO(script, null));
    }

    /**
     * 修改监控信息状态
     *
     * @param scriptId   脚本ID
     * @param statusEnum 状态枚举
     */
    private void updateScriptMonitorStatus(String scriptId, RunStatusEnum statusEnum) {
        ScriptMonitor kScriptMonitor = kScriptMonitorMapper.selectBySid(scriptId);
        if (kScriptMonitor == null) {
            kScriptMonitor = new ScriptMonitor();
            kScriptMonitor.setId(StringUtil.generateUniqueId());
            kScriptMonitor.setMonitorFail(0);
            kScriptMonitor.setMonitorSuccess(0);
            kScriptMonitor.setMonitorScriptId(scriptId);
            kScriptMonitor.setRunStatus(System.currentTimeMillis() + "-");
            kScriptMonitor.setMonitorStatus(statusEnum.getCode());
            kScriptMonitorMapper.insert(kScriptMonitor);
        } else {
            switch (statusEnum) {
                case RUN:
                    String runStatus = kScriptMonitor.getRunStatus();
                    if (runStatus.endsWith("-")) {
                        runStatus = runStatus.concat(String.valueOf(System.currentTimeMillis()));
                    }
                    kScriptMonitor.setRunStatus(runStatus.concat(",").concat(System.currentTimeMillis() + "-"));
                    break;
                case STOP:
                    kScriptMonitor.setRunStatus(kScriptMonitor.getRunStatus().concat(String.valueOf(System.currentTimeMillis())));
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + statusEnum);
            }
            kScriptMonitor.setMonitorStatus(statusEnum.getCode());
            kScriptMonitorMapper.updateById(kScriptMonitor);
        }
    }

    /**
     * 根据定时策略和作业组装执行参数
     *
     * @param script 作业信息
     * @param cron   定时策略
     * @return {@link QuartzDTO}
     */
    private QuartzDTO getQuartzDTO(Script script, String cron) {
        String categoryId = script.getCategoryId() == null ? "-" : String.valueOf(script.getCategoryId());
        QuartzDTO dto = new QuartzDTO();
        String scriptType = "JOB";
        if (script.getScriptType().equals(ScriptTypeEnum.TRANS.getCode())) {
            scriptType = "TRANS";
        }
        dto.setJobName(scriptType + "@" + script.getId());
        dto.setJobGroupName(scriptType + "_GROUP@" + categoryId + "@" + script.getId());
        dto.setTriggerName(scriptType + "_TRIGGER@" + script.getId());
        dto.setTriggerGroupName(scriptType + "_TRIGGER_GROUP@" + categoryId + "@" + script.getId());
        if (StringUtil.hasText(cron)) {
            dto.setCron(cron);
        }
        dto.setJobClass(ScriptQuartz.class);
        dto.setJobDataMap(new JobDataMap(ImmutableMap.of("id", script.getId())));
        return dto;
    }
}
