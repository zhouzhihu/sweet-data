package com.egrand.sweetdata.spring.boot.starter;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sweet")
@Data
public class SweetDataProperties {

    /**
     * 加密盐
     */
    private String salt;

    /**
     * 加密次数
     */
    private Integer hashIterations;

    /**
     * 是否需要登录
     */
    private boolean shouldLogin;

    /**
     * Spoon界面URL
     */
    private String spoonUrl;
}
