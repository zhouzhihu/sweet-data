package com.egrand.sweetdata.kettle.config;

import com.egrand.sweetdata.core.provider.Initializer;
import com.egrand.sweetdata.kettle.server.KettleInitializerImpl;
import com.egrand.sweetdata.kettle.server.factory.ExecuteFactory;
import com.egrand.sweetdata.kettle.server.factory.IExecuteFactory;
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
 * kettle异步线程池配置
 */
@Slf4j
@Configuration
@EnableConfigurationProperties({SweetKettleProperties.class, SweetRepositoryPoolProperties.class,
        SweetKettleExecutePoolProperties.class, SystemVariableProperties.class})
@Import({KettleExecutePoolConfiguration.class, SweetRepositoryPoolAutoConfiguration.class})
public class KettleConfiguration {

    @Bean
    public IExecuteFactory executeFactory() {
        return new ExecuteFactory();
    }

    @Bean
    public Initializer initializer() {
        return new KettleInitializerImpl();
    }
}
