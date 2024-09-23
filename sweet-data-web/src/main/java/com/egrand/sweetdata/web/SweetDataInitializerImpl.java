package com.egrand.sweetdata.web;

import com.egrand.sweetdata.core.SweetInitializerImpl;
import com.egrand.sweetdata.web.service.ScriptService;
import com.egrand.sweetdata.web.service.schedule.IScriptSchedulerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

public class SweetDataInitializerImpl extends SweetInitializerImpl {

    private ApplicationContext applicationContext;

    @Autowired
    private IScriptSchedulerFactory scriptSchedulerFactory;

    @Autowired
    private ScriptService scriptService;

    @Override
    public void initOther() {
        try {
            this.scriptSchedulerFactory.init(this.applicationContext);
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 系统重启后，检查正在运行中的任务，添加至Quartz
        this.scriptService.initScriptJob();
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
