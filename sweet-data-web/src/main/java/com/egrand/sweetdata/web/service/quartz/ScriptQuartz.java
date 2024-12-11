package com.egrand.sweetdata.web.service.quartz;

import cn.hutool.core.date.DateUtil;
import com.egrand.sweetdata.core.provider.execute.IExecuteFactory;
import com.egrand.sweetdata.core.utils.Constant;
import com.egrand.sweetdata.core.utils.SpringContextHolder;
import com.egrand.sweetdata.web.model.entity.Script;
import com.egrand.sweetdata.web.service.ScriptService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 脚本任务定时任务执行器
 * 因为定时器的job类和kettle的job类名一样，因此这里采用继承{@code org.quartz。InterruptableJob}类
 */
@Slf4j
@DisallowConcurrentExecution
public class ScriptQuartz implements InterruptableJob {

    @SneakyThrows
    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        // 此处无法使用常规注入方式注入bean
        IExecuteFactory executeFactory = SpringContextHolder.getBean(IExecuteFactory.class);
        ScriptService scriptService = SpringContextHolder.getBean(ScriptService.class);
        // 本次执行时间
        Date executeTime = jobExecutionContext.getFireTime();
        // 下一次任务时间
        Date nextExecuteTime = jobExecutionContext.getNextFireTime();
        // 获取传入过来的作业ID
        String scriptId = jobExecutionContext.getMergedJobDataMap().getString("id");
        Script script = scriptService.getById(scriptId);
        Map<String, String> runArgMap = new HashMap<>();
        runArgMap.putAll(scriptService.getModelRunArg(null, script));
        runArgMap.put(Constant.SCRIPT_RUN_ARG_CUR_EXECUTE_TIME, DateUtil.formatDateTime(executeTime));
        executeFactory.execute(script, runArgMap, executeTime, nextExecuteTime);
    }

    @Override
    public void interrupt() throws UnableToInterruptJobException {

    }
}
