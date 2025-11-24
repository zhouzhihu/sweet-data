package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.enums.GlobalStatusEnum;
import com.egrand.sweetdata.core.enums.RunStatusEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.execute.IExecuteFactory;
import com.egrand.sweetdata.core.provider.execute.enums.RunTypeEnum;
import com.egrand.sweetdata.core.provider.script.ScriptProviderService;
import com.egrand.sweetdata.core.utils.Constant;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.web.mapper.QuartzMapper;
import com.egrand.sweetdata.web.mapper.RepositoryMapper;
import com.egrand.sweetdata.web.mapper.ScriptMapper;
import com.egrand.sweetdata.web.mapper.ScriptMonitorMapper;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.*;
import com.egrand.sweetdata.web.service.ScriptService;
import com.egrand.sweetdata.web.service.schedule.ScriptSchedulerFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.HashMap;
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
    public Script addModelScript(EgdUser egdUser, Long modelId, String modelScriptType, Long repId, String scriptId,
                                  String scriptName, String scriptType, String scriptPath, JSONObject scriptExtendedSetting,
                                  Long quartzId, String quartzCron, String runLogLevel, Map<String, String> scriptParams) {
        Script script = new Script();
        if (null != quartzId) {
            script.setScriptStatus(RunStatusEnum.RUN.getCode());
            script.setScriptQuartz(quartzId);
        } else if (StrUtil.isNotEmpty(quartzCron)) {
            script.setScriptStatus(RunStatusEnum.RUN.getCode());
            script.setScriptQuartzCron(quartzCron);
        }
        else {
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
        script.setScriptExtendedSetting(JSONUtil.toJsonStr(scriptExtendedSetting));
        script.setScriptLogLevel(runLogLevel);
        script.setAddTime(new Date());
        script.setAddUser(egdUser.getId());
        script.setAddUserName(egdUser.getNickname());
        script.setEditTime(new Date());
        script.setEditUser(egdUser.getId());
        script.setEditUserName(egdUser.getNickname());
        script.setScriptParams(JSONUtil.toJsonStr(scriptParams));
        this.scriptMapper.insert(script);
        return script;
    }

    @Override
    public void delModelScript(EgdUser egdUser, Long modelId, String modelScriptType) throws Exception {
        Script script = this.getModelScript(egdUser, modelId, modelScriptType);
        if (null == script)
            return;
        // 删除资源库脚本
        this.scriptProviderService.delete(script.getScriptRepositoryIdStr(), script.getScriptId(), script.getScriptType());
        // TODO 删除监控记录
        // TODO 删除执行记录
        // 移除周期性任务
        if (null != script.getScriptQuartz() || StrUtil.isNotEmpty(script.getScriptQuartzCron()))
            this.scriptSchedulerFactory.removeJob(script);
        QueryWrapper<Script> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        queryWrapper.eq("model_script_type", modelScriptType);
        this.baseMapper.delete(queryWrapper);
    }

    @Override
    public Script getModelScript(EgdUser egdUser, Long modelId, String modelScriptType) {
        QueryWrapper<Script> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        queryWrapper.eq("model_script_type", modelScriptType);
        return this.baseMapper.selectOne(queryWrapper);
    }

    @Override
    public Map<String, String> getModelRunArg(EgdUser egdUser, Script script) {
        Map<String, String> runArgMap = new HashMap<>();
        runArgMap.put(Constant.SCRIPT_RUN_ARG_SCRIPT_ID, String.valueOf(script.getId()));
        runArgMap.put(Constant.SCRIPT_RUN_ARG_LINK_ID, String.valueOf(script.getModelId()));
        runArgMap.put(Constant.SCRIPT_RUN_ARG_LINK_TYPE, String.valueOf(script.getScriptType()));
        runArgMap.put(Constant.SCRIPT_RUN_ARG_BASE_URL, this.getServerUrl());
        ScriptMonitor scriptMonitor = this.getOrCreateModelScriptMonitor(script);
        runArgMap.put(Constant.SCRIPT_RUN_ARG_LAST_EXECUTE_TIME,
                null != scriptMonitor && null != scriptMonitor.getLastSuccessTime() ?  DateUtil.formatDateTime(scriptMonitor.getLastSuccessTime()) : "");
        // 执行参数加入到 job 中
        String scriptParams = script.getScriptParams();
        if (!StringUtils.isEmpty(scriptParams)) {
            Map jsonToMap = JSON.parseObject(scriptParams);
            runArgMap.putAll(jsonToMap);
        }
        return runArgMap;
    }

    /**
     * 在Web环境中获取完整URL
     */
    private String getServerUrl() {
        try {
            ServletRequestAttributes requestAttributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (requestAttributes != null) {
                HttpServletRequest request = requestAttributes.getRequest();
                String localAddr = request.getLocalAddr();
                int serverPort = request.getServerPort();
                return "http://" + localAddr + ":" + serverPort;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private ScriptMonitor getOrCreateModelScriptMonitor(Script script) {
        ScriptMonitor kScriptMonitor = this.kScriptMonitorMapper.selectBySid(script.getId());
        if (kScriptMonitor == null) {
            kScriptMonitor = new ScriptMonitor();
            kScriptMonitor.setMonitorFail(0);
            kScriptMonitor.setMonitorSuccess(0);
            kScriptMonitor.setMonitorScriptId(script.getId());
            kScriptMonitor.setAddTime(new Date());
            kScriptMonitor.setEditTime(new Date());
            this.kScriptMonitorMapper.insert(kScriptMonitor);
        } else {
            kScriptMonitor.setEditTime(new Date());
            this.kScriptMonitorMapper.updateById(kScriptMonitor);
        }
        return kScriptMonitor;
    }

    @Override
    public ScriptMonitor getModelScriptMonitor(EgdUser egdUser, Long modelId, String modelScriptType) {
        // 查询转换信息
        Script script = this.getModelScript(egdUser, modelId, modelScriptType);
        if (null == script)
            return null;
        return this.kScriptMonitorMapper.selectBySid(script.getId());
    }

    @Override
    public void initScriptJob() {
        log.info("系统重启，检查需要执行的任务，并启动。");
        QueryWrapper<Script> qw = new QueryWrapper();
        qw.eq("SCRIPT_STATUS", "1");
        List<Script> list = this.list(qw);
        list.forEach(script -> {
            if (null != script.getScriptQuartz()) {
                // 查询定时策略
                Quartz quartz = quartzMapper.selectById(script.getScriptQuartz());
                if (quartz != null) {
                    if (StringUtil.hasText(quartz.getQuartzCron())) {
                        // 添加定时任务
                        this.scriptSchedulerFactory.addCronJob(script, quartz.getQuartzCron());
                    }
                }
            } else if (StrUtil.isNotEmpty(script.getScriptQuartzCron())) {
                // 添加定时任务
                this.scriptSchedulerFactory.addCronJob(script, script.getScriptQuartzCron());
            }
        });
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void stopAllScript(EgdUser egdUser) {
        List<Script> scriptList = scriptMapper.selectList(new QueryWrapper<>());
        scriptList.forEach((script) -> stopScript(egdUser, script.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void stopScript(EgdUser egdUser, Long id) {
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
    private void updateScriptMonitorStatus(EgdUser egdUser, Long scriptId, RunStatusEnum statusEnum) {
        ScriptMonitor kScriptMonitor = kScriptMonitorMapper.selectBySid(scriptId);
        if (kScriptMonitor == null) {
            kScriptMonitor = new ScriptMonitor();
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
