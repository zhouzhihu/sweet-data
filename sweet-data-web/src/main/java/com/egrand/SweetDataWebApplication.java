package com.egrand;

import com.egrand.sweetdata.web.SweetDataInitializerImpl;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import({SweetDataInitializerImpl.class})
@MapperScan(basePackages = { "com.egrand.sweetdata.web.mapper", "com.egrand.sweetdata.api.mapper" })
public class SweetDataWebApplication {
    public static void main(String[] args) {
        SpringApplication.run(SweetDataWebApplication.class, args);
    }
}