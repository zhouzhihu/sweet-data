package com.egrand.sweetdata.core.config;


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

    /**
     * WebSocket地址
     */
    private String websocketUrl;

    /**
     * 定时任务框架
     */
    private String schedulerType;

    /**
     * 驱动路径
     */
    private String drivesDir;
}
