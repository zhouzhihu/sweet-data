package com.egrand.sweetdata.core.config;


import com.egrand.sweetdata.core.utils.FileUtil;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.Charset;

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
     * WebSocket地址
     */
    private String websocketUrl;

    /**
     * 定时任务框架
     */
    private String schedulerType;

    /**
     * 日志文件输出路径
     */
    public static String logFilePath;

    /**
     * kettle编码设置
     */
    public static Charset encoding;

    public void setLogFilePath(String logFilePath) {
        SweetDataProperties.logFilePath = FileUtil.replaceSeparator(logFilePath);
    }

    public void setEncoding(Charset encoding) {
        SweetDataProperties.encoding = encoding;
    }
}
