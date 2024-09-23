package com.egrand.sweetdata.web;

import com.egrand.sweetdata.core.SweetInitializerImpl;
import com.egrand.sweetdata.web.service.schedule.IScriptSchedulerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

public class SweetDataInitializerImpl extends SweetInitializerImpl {

    private ApplicationContext applicationContext;

    @Autowired
    private IScriptSchedulerFactory scriptSchedulerFactory;

    @Override
    public void initOther() {
        try {
            this.scriptSchedulerFactory.init(this.applicationContext);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
