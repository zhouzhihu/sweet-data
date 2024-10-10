package com.egrand.sweetdata.kettle.config;

import com.egrand.sweetdata.core.provider.Initializer;
import com.egrand.sweetdata.core.provider.database.service.DataBaseService;
import com.egrand.sweetdata.core.provider.database.service.DataPreviewService;
import com.egrand.sweetdata.kettle.server.KettleInitializerImpl;
import com.egrand.sweetdata.kettle.server.database.DataBaseServiceImpl;
import com.egrand.sweetdata.kettle.server.database.DataPreviewServiceImpl;
import com.egrand.sweetdata.kettle.server.factory.ExecuteFactory;
import com.egrand.sweetdata.core.provider.execute.IExecuteFactory;
import com.egrand.sweetdata.kettle.server.properties.SweetKettleExecutePoolProperties;
import com.egrand.sweetdata.kettle.server.properties.SweetKettleProperties;
import com.egrand.sweetdata.kettle.server.properties.SweetRepositoryPoolProperties;
import com.egrand.sweetdata.kettle.server.properties.SystemVariableProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * kettle配置
 */
@Slf4j
@Configuration
@EnableConfigurationProperties({SweetKettleProperties.class, SweetRepositoryPoolProperties.class,
        SweetKettleExecutePoolProperties.class, SystemVariableProperties.class})
@Import({KettleExecutePoolConfiguration.class, SweetRepositoryPoolAutoConfiguration.class})
public class KettleConfiguration {

    /**
     * 执行工厂，kettle执行入口
     * @return
     */
    @Bean
    public IExecuteFactory executeFactory() {
        return new ExecuteFactory();
    }

    /**
     * 系统启动完成后初始化
     * @return
     */
    @Bean
    public Initializer kettleInitializerImpl() {
        return new KettleInitializerImpl();
    }

    /**
     * 数据库相关实现
     * @return
     */
    @Bean
    public DataBaseService dataBaseService() {
        return new DataBaseServiceImpl();
    }

    /**
     * 数据源预览实现
     * @return
     */
    @Bean
    public DataPreviewService dataPreviewService() {
        return new DataPreviewServiceImpl();
    }
}
