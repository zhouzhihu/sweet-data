package com.egrand.sweetdata.kettle.server.factory;

import com.alibaba.fastjson.JSON;
import com.egrand.sweetdata.core.dto.TransExecutorStepDTO;
import com.egrand.sweetdata.core.provider.execute.IExecuteFactory;
import com.egrand.sweetdata.kettle.dto.ExecutorDTO;
import com.egrand.sweetdata.core.provider.execute.enums.RunTypeEnum;
import com.egrand.sweetdata.core.provider.execute.enums.ScriptTypeEnum;
import com.egrand.sweetdata.core.event.EventAction;
import com.egrand.sweetdata.core.event.ScriptEvent;
import com.egrand.sweetdata.kettle.server.utils.RepositoryUtil;
import com.egrand.sweetdata.core.provider.execute.entity.SweetScript;
import com.egrand.sweetdata.kettle.server.service.ExecutorService;
import com.egrand.sweetdata.kettle.vo.ExecutorParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.pentaho.di.core.exception.KettleException;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import java.util.*;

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
        Long scriptId = script.getId();
        try {
            // 创建执行参数对象
            ExecutorParam executorParam = new ExecutorParam();
            executorParam.setExecutorId(scriptId);
            executorParam.setRunType(RunTypeEnum.getEnum(script.getExecuteType()));
            executorParam.setScriptType(ScriptTypeEnum.getEnum(script.getScriptType()));
            executorParam.setLogLevel(script.getScriptLogLevel());
            executorParam.setSafeModeEnabled(false);
            executorParam.setPreview(true);
            executorParam.setPreviewSize(100);
            executorParam.setVariables(params);
            List<ExecutorDTO> executorDTOList = new ArrayList<>();
            // 判断是执行资源库还是执行文件脚本
            switch (RunTypeEnum.getEnum(script.getExecuteType())) {
                case REP:
                    executorParam.setRep(RepositoryUtil.getAbstractRepository(script.getScriptRepositoryIdStr()));
                    executorService.asyncExecuteByRepository(script.getScriptPath(), script.getScriptName(),
                            executorParam, result -> executorDTOList.add((ExecutorDTO) result.getData())
                    );
                    break;
                case FILE:
                    executorService.asyncExecuteByFile(script.getScriptPath(), executorParam,
                            result -> executorDTOList.add((ExecutorDTO) result.getData())
                    );
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + RunTypeEnum.getEnum(script.getExecuteType()));
            }
            // 执行作业并返回日志
            StringBuffer logText = new StringBuffer();
            List<TransExecutorStepDTO> executorSteps = new ArrayList<>();
            executorDTOList.forEach(executorDTO -> {
                logText.append(executorDTO.getLog());
                if (null != executorDTO.getExecutorSteps())
                    executorSteps.addAll(executorDTO.getExecutorSteps());
            });
            if (executorDTOList.stream().filter(o -> o.getErrors() > 0).count() > 0) {
                this.applicationContext.publishEvent(new ScriptEvent("Script", EventAction.SCRIPT_FAILED, script.getId(),
                        executeTime, nextExecuteTime, logText.toString(), executorSteps));
            } else {
                this.applicationContext.publishEvent(new ScriptEvent("Script", EventAction.SCRIPT_STOP, script.getId(),
                        executeTime, nextExecuteTime, logText.toString(), executorSteps));
            }
        } catch (KettleException e) {
            this.applicationContext.publishEvent(new ScriptEvent("Script",
                    EventAction.SCRIPT_FAILED, script.getId(), executeTime, nextExecuteTime, e.getMessage()));
            return;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
