package com.egrand.sweetdata.spring.boot.starter;


import com.egrand.sweetdata.core.config.SweetDataProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@EnableConfigurationProperties({SweetDataProperties.class})
public class SweetDataAutoConfiguration {

}
