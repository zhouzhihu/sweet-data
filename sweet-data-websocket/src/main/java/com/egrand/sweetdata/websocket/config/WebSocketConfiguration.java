package com.egrand.sweetdata.websocket.config;

import com.egrand.sweetdata.websocket.handler.WebSocketDispatcher;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistration;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableConfigurationProperties({SweetWebSocketProperties.class})
@EnableWebSocket
public class WebSocketConfiguration implements WebSocketConfigurer, ApplicationContextAware {

    @Autowired
    private SweetWebSocketProperties webSocketProperties;

    private ApplicationContext applicationContext;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        WebSocketDispatcher dispatcher = new WebSocketDispatcher(applicationContext, webSocketProperties.getInstanceId());
        WebSocketHandlerRegistration registration = registry.addHandler(dispatcher, webSocketProperties.getWebsocketPath());
        if (webSocketProperties.isSupportCrossDomain()) {
            registration.setAllowedOrigins("*");
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
