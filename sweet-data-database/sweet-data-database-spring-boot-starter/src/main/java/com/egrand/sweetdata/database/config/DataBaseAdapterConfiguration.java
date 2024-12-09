package com.egrand.sweetdata.database.config;

import com.egrand.sweetdata.api.service.SweetApiExecutor;
import com.egrand.sweetdata.core.provider.Initializer;
import com.egrand.sweetdata.core.provider.database.service.DatabaseQueryProviderService;
import com.egrand.sweetdata.database.DatabaseInitializerImpl;
import com.egrand.sweetdata.database.configure.DataSourceRepositoryProperties;
import com.egrand.sweetdata.database.service.DataSourceRepositoryService;
import com.egrand.sweetdata.database.service.DatabaseQueryProviderServiceImpl;
import com.egrand.sweetdata.database.service.dialect.DBDialectAdapter;
import com.egrand.sweetdata.database.service.impl.DataSourceRepositoryServiceImpl;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({DataSourceRepositoryProperties.class})
public class DataBaseAdapterConfiguration {

    /**
     * 系统启动完成后初始化
     * @return
     */
    @Bean
    public Initializer databaseInitializerImpl() {
        return new DatabaseInitializerImpl();
    }

    /**
     * 数据源资源服务
     * @return
     */
    @Bean
    public DataSourceRepositoryService dataSourceRepositoryService() {
        return new DataSourceRepositoryServiceImpl();
    }

    /**
     * 数据库查询服务
     * @return
     */
    @Bean
    public DatabaseQueryProviderService databaseQueryProviderService(SweetApiExecutor sweetApiExecutor) {
        DBDialectAdapter DBDialectAdapter = new DBDialectAdapter();
        return new DatabaseQueryProviderServiceImpl(sweetApiExecutor, DBDialectAdapter);
    }
}
