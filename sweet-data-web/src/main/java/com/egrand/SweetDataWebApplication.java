package com.egrand;

import com.egrand.sweetdata.web.config.SweetInitializerImpl;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import({SweetInitializerImpl.class})
@MapperScan(basePackages = "com.egrand.sweetdata.web.mapper")
public class SweetDataWebApplication {
    public static void main(String[] args) {
        SpringApplication.run(SweetDataWebApplication.class, args);
    }
}