package com.egrand.sweetdata.api.service.impl;

import com.egrand.sweetapi.core.ModuleService;
import com.egrand.sweetapi.core.script.DynamicScriptContext;
import com.egrand.sweetapi.core.script.impl.JsDynamicScriptContext;
import com.egrand.sweetapi.modules.ModuleServiceFactory;
import com.egrand.sweetdata.api.service.SweetApiExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import static com.egrand.sweetapi.core.utils.Constants.VAR_NAME_MODULE_LOG;

@Slf4j
@Component
public class SweetApiExecutorImpl implements SweetApiExecutor {

    @Autowired
    private ModuleServiceFactory moduleServiceFactory;

    @Override
    public <T> T execute(String script) throws Exception {
        return this.execute(script, new HashMap<>());
    }

    @Override
    public <T> T execute(String script, Map<String, Object> context) throws Exception {
        DynamicScriptContext scriptContext = this.createScriptContext();
        scriptContext.putMapIntoContext(context);
        scriptContext.set(VAR_NAME_MODULE_LOG, log);
        setUpModule(scriptContext);
        return (T) scriptContext.execute(script);
    }

    /**
     * 创建脚本上下文
     * @return 上下文
     */
    private DynamicScriptContext createScriptContext() {
        return new JsDynamicScriptContext();
    }

    /**
     * 安装Module模块
     * @param context
     */
    private void setUpModule(DynamicScriptContext context) {
        // 注入ModuleService Bean
        Map<String, ModuleService> moduleServiceMap = this.moduleServiceFactory.listPluginService();
        if (null != moduleServiceMap && moduleServiceMap.size() != 0) {
            moduleServiceMap.keySet().forEach(key -> context.set(moduleServiceMap.get(key).getType(), moduleServiceMap.get(key)));
        }
        // 注入注解Module
        Map<String, Object> annotateModuleMap = this.moduleServiceFactory.getAnnotateModuleMap();
        if (null != annotateModuleMap && annotateModuleMap.size() != 0) {
            annotateModuleMap.keySet().forEach(key -> context.set(key, annotateModuleMap.get(key)));
        }
    }
}
