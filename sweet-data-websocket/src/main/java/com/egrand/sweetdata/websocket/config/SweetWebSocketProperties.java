package com.egrand.sweetdata.websocket.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.UUID;

/**
 * 客户端配置信息
 *
 */
@ConfigurationProperties(prefix = "sweet.websocket")
public class SweetWebSocketProperties {
    /**
     * websocket路径
     */
    private String websocketPath = "/console";

    /**
     * 实例ID，集群环境下，要保证每台机器不同。默认启动后随机生成uuid
     */
    private String instanceId = UUID.randomUUID().toString();

    /**
     * 是否启用跨域支持
     *
     */
    private boolean supportCrossDomain = true;


    public String getWebsocketPath() {
        return websocketPath;
    }

    public void setWebsocketPath(String websocketPath) {
        this.websocketPath = websocketPath;
    }

    public String getInstanceId() {
        return instanceId;
    }

    public void setInstanceId(String instanceId) {
        this.instanceId = instanceId;
    }

    public boolean isSupportCrossDomain() {
        return supportCrossDomain;
    }

    public void setSupportCrossDomain(boolean supportCrossDomain) {
        this.supportCrossDomain = supportCrossDomain;
    }
}
