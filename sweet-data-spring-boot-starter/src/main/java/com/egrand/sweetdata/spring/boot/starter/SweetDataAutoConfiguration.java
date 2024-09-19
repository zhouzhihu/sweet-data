package com.egrand.sweetdata.spring.boot.starter;


import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Slf4j
@Configuration
@EnableConfigurationProperties({SweetDataProperties.class, SweetKettleProperties.class, SweetRepositoryPoolProperties.class})
@Import({SweetRepositoryPoolAutoConfiguration.class})
public class SweetDataAutoConfiguration {

}
