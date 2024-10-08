package com.egrand.sweetdata.spring.boot.starter;


import com.egrand.sweetdata.core.config.SweetDataProperties;
import com.egrand.sweetdata.core.http.HttpModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@EnableConfigurationProperties({SweetDataProperties.class})
public class SweetDataAutoConfiguration {

    @Bean
    public HttpModule httpModule() {
        return new HttpModule();
    }
}
