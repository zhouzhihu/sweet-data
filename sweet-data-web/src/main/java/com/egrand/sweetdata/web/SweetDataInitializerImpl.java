package com.egrand.sweetdata.web;

import com.egrand.sweetdata.core.provider.Initializer;
import com.egrand.sweetdata.web.service.ScriptService;
import com.egrand.sweetdata.web.service.schedule.IScriptSchedulerFactory;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;
import java.util.Map;

/**
 * 系统初始化完成后执行操作
 */
@Slf4j
public class SweetDataInitializerImpl implements ApplicationListener<ApplicationEvent>, ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Autowired
    private IScriptSchedulerFactory scriptSchedulerFactory;

    @Autowired
    private ScriptService scriptService;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    @SneakyThrows
    @Override
    public void onApplicationEvent(ApplicationEvent applicationEvent) {
        if (applicationEvent instanceof ApplicationReadyEvent) {
            // 初始化定时任务执行器
            try {
                this.scriptSchedulerFactory.init(this.applicationContext);
            } catch (Exception e) {
                e.printStackTrace();
            }
            // 系统重启后，检查正在运行中的任务，添加至定时任务中
            this.scriptService.initScriptJob();
            // 加载其他启动时初始化
            Map<String, Initializer> initializerMap = applicationContext.getBeansOfType(Initializer.class);
            if (null != initializerMap && initializerMap.size() != 0) {
                initializerMap.forEach((k, v) -> {
                    v.init(this.applicationContext);
                });
            }
        }
    }
}
