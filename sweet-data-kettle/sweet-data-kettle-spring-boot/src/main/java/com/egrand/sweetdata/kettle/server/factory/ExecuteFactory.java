package com.egrand.sweetdata.kettle.server.factory;

import com.alibaba.fastjson.JSON;
import com.egrand.sweetdata.core.enums.RunTypeEnum;
import com.egrand.sweetdata.core.enums.ScriptTypeEnum;
import com.egrand.sweetdata.core.event.EventAction;
import com.egrand.sweetdata.core.event.ScriptEvent;
import com.egrand.sweetdata.kettle.server.utils.RepositoryUtil;
import com.egrand.sweetdata.kettle.server.factory.entity.SweetScript;
import com.egrand.sweetdata.kettle.server.service.ExecutorService;
import com.egrand.sweetdata.kettle.vo.ExecutorParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.pentaho.di.core.exception.KettleException;
import org.pentaho.di.core.logging.LogLevel;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class ExecuteFactory implements IExecuteFactory, ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Autowired
    private ExecutorService executorService;

    @Override
    public void execute(SweetScript script, Date executeTime, Date nextExecuteTime) {
        // 发布脚本开始事件
        this.applicationContext.publishEvent(new ScriptEvent("Script",
                EventAction.SCRIPT_START, script.getId(), executeTime));
        // 执行参数加入到 job 中
        Map<String, String> params = new HashMap<>();
        String scriptParams = script.getScriptParams();
        if (!StringUtils.isEmpty(scriptParams)) {
            Map jsonToMap = JSON.parseObject(scriptParams);
            params.putAll(jsonToMap);
        }
        // 执行作业并返回日志
        String logText = "";
        String scriptId = script.getId();
        try {
            // 判断是执行资源库还是执行文件脚本
            switch (RunTypeEnum.getEnum(script.getExecuteType())) {
                case REP:
                    if (script.getScriptType() == ScriptTypeEnum.JOB.getCode() || script.getScriptType().equals(ScriptTypeEnum.JOB.getCode())) {
                        logText = JobExecute.run(RepositoryUtil.getAbstractRepository(script.getScriptRepositoryId())
                                , script.getScriptPath(), script.getScriptName()
                                , null, params
                                , LogLevel.getLogLevelForCode(script.getScriptLogLevel()), scriptId);
                    } else {
                        // 创建执行参数对象
                        ExecutorParam executorParam = new ExecutorParam();
                        executorParam.setExecutorId(scriptId);
                        executorParam.setLogLevel(script.getScriptLogLevel());
                        executorParam.setSafeModeEnabled(false);
                        executorParam.setPreview(true);
                        executorParam.setPreviewSize(100);
                        executorParam.setVariables(params);
                        StringBuffer tmp = new StringBuffer();
                        executorService.asyncExecuteByRepository(RepositoryUtil.getAbstractRepository(script.getScriptRepositoryId()),
                                script.getScriptPath(), script.getScriptName(), executorParam, result -> tmp.append(result.getContent())
                        );
                        logText = tmp.toString();
                    }
                    break;
                case FILE:
                    if (script.getScriptType() == ScriptTypeEnum.JOB.getCode() || script.getScriptType().equals(ScriptTypeEnum.JOB.getCode())) {
                        logText = JobExecute.run(script.getScriptPath(), params
                                , LogLevel.getLogLevelForCode(script.getScriptLogLevel()), scriptId);
                    } else {
                        // 创建执行参数对象
                        ExecutorParam executorParam = new ExecutorParam();
                        executorParam.setExecutorId(scriptId);
                        executorParam.setLogLevel(script.getScriptLogLevel());
                        executorParam.setSafeModeEnabled(false);
                        executorParam.setPreview(true);
                        executorParam.setPreviewSize(100);
                        executorParam.setVariables(params);
                        StringBuffer tmp = new StringBuffer();
                        executorService.asyncExecuteByFile(script.getScriptPath(), executorParam, result -> tmp.append(result.getContent()));
                        logText = tmp.toString();
                    }
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + RunTypeEnum.getEnum(script.getExecuteType()));
            }
        } catch (KettleException e) {
            logText = e.getMessage();
            this.applicationContext.publishEvent(new ScriptEvent("Script",
                    EventAction.SCRIPT_FAILED, script.getId(), executeTime, nextExecuteTime, logText));
            return;
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.applicationContext.publishEvent(new ScriptEvent("Script",
                EventAction.SCRIPT_STOP, script.getId(), executeTime, nextExecuteTime, logText));
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
