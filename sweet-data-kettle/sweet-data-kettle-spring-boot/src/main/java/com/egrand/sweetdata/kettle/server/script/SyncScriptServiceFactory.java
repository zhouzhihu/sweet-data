package com.egrand.sweetdata.kettle.server.script;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import java.util.Map;

/**
 * 同步脚本生成工厂
 */
public class SyncScriptServiceFactory implements ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    public SyncScriptService getSyncScriptService(String type) {
        Map<String, SyncScriptService> syncScriptServiceMap = this.applicationContext.getBeansOfType(SyncScriptService.class);
        for (SyncScriptService syncScriptService : syncScriptServiceMap.values()) {
            if (syncScriptService.isMatch(type))
                return syncScriptService;
        }
        return null;
    }
}
