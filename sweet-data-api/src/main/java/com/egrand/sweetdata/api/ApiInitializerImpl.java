package com.egrand.sweetdata.api;

import com.egrand.sweetdata.api.service.ApiService;
import com.egrand.sweetdata.core.provider.Initializer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ApiInitializerImpl implements Initializer {

    @Autowired
    private ApiService apiService;

    @Override
    public void init(ApplicationContext applicationContext) {
        log.info("开始加载API资源....");
        this.apiService.initialize();
        log.info("加载API资源完成！");
    }
}
