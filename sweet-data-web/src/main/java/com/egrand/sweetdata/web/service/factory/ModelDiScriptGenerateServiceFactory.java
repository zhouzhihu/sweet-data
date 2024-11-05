package com.egrand.sweetdata.web.service.factory;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 模型脚本生成服务工厂
 */
@Component
public class ModelDiScriptGenerateServiceFactory implements ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    public ModelDiScriptGenerateService getGenerateService(String type) {
        Map<String, ModelDiScriptGenerateService> modelDiScriptGenerationServiceMap = this.applicationContext
                .getBeansOfType(ModelDiScriptGenerateService.class);
        for (ModelDiScriptGenerateService modelDiScriptGenerateService : modelDiScriptGenerationServiceMap.values()) {
            if (modelDiScriptGenerateService.isMatch(type))
                return modelDiScriptGenerateService;
        }
        return null;
    }
}
