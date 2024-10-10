package com.egrand.sweetdata.database;

import com.egrand.sweetdata.core.provider.Initializer;
import com.egrand.sweetdata.database.service.DataSourceRepositoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

@Slf4j
public class DatabaseInitializerImpl implements Initializer {

    @Autowired
    private DataSourceRepositoryService dataSourceRepositoryService;

    @Override
    public void init(ApplicationContext applicationContext) {
        log.info("开始加载数据源资源....");
        this.dataSourceRepositoryService.pullDataSource();
        log.info("加载数据源资源完成！");
    }
}
