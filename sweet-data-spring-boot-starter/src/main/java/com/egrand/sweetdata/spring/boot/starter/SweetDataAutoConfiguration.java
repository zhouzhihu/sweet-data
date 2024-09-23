package com.egrand.sweetdata.spring.boot.starter;


import com.egrand.sweetdata.core.config.SweetDataProperties;
import com.egrand.sweetdata.core.config.SweetKettleProperties;
import com.egrand.sweetdata.core.config.SweetRepositoryPoolProperties;
import com.egrand.sweetdata.core.http.HttpModule;
import com.egrand.sweetdata.core.script.ExecuteFactory;
import com.egrand.sweetdata.core.script.IExecuteFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Slf4j
@Configuration
@EnableConfigurationProperties({SweetDataProperties.class, SweetKettleProperties.class, SweetRepositoryPoolProperties.class})
@Import({SweetRepositoryPoolAutoConfiguration.class})
public class SweetDataAutoConfiguration {

    @Bean
    public IExecuteFactory executeFactory() {
        return new ExecuteFactory();
    }

    @Bean
    public HttpModule httpModule() {
        return new HttpModule();
    }
}
