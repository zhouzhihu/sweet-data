package com.egrand.sweetdata.web.service.schedule;

import com.egrand.sweetdata.core.config.SweetDataProperties;
import com.egrand.sweetdata.web.model.entity.Script;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 脚本任务执行框架工厂实现
 */
@Component
public class ScriptSchedulerFactory implements IScriptSchedulerFactory {

    @Autowired
    private SweetDataProperties sweetDataProperties;

    /**
     * 脚本定时任务执行器
     */
    private IScriptScheduler scriptScheduler;


    @Override
    public void init(ApplicationContext applicationContext) throws Exception {
        Map<String, IScriptScheduler> controlMap = applicationContext.getBeansOfType(IScriptScheduler.class);
        controlMap.forEach((k, v) -> {
            if (sweetDataProperties.getSchedulerType().equals(v.getSchedulerType())) {
                this.scriptScheduler = v;
            }
        });
        if (null == this.scriptScheduler)
            throw new Exception("没有找到定时任务执行器类型[" + sweetDataProperties.getSchedulerType() + "]，无法定时任务!");
    }

    @Override
    public boolean addCronJob(Script script, String cron) {
        return this.scriptScheduler.addCronJob(script, cron);
    }

    @Override
    public boolean updateCronJob(Script script, String cron) {
        return this.scriptScheduler.updateCronJob(script, cron);
    }

    @Override
    public boolean removeJob(Script script) {
        return this.scriptScheduler.removeJob(script);
    }
}
