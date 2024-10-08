package com.egrand.sweetdata.kettle.server.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = SweetRepositoryPoolProperties.PREFIX)
@Data
public class SweetRepositoryPoolProperties {
    public static final String PREFIX = "sweet.kettle.repository";
    /**
     * 最大空闲
     */
    private int maxIdle = 5;
    /**
     * 最大总数
     */
    private int maxTotal = 10;
    /**
     * 最小空闲
     */
    private int minIdle = 2;

    /**
     * 初始化连接数
     */
    private int initialSize = 3;
}
