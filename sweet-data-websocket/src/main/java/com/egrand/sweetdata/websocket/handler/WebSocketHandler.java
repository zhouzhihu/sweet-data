package com.egrand.sweetdata.websocket.handler;

import com.egrand.sweetdata.websocket.ConsoleSession;
import org.springframework.context.ApplicationContext;

/**
 * WebSocket处理者接口
 */
public interface WebSocketHandler {

    /**
     * 处理
     * @param session session
     * @param payload 内容
     * @return
     */
    boolean handle(ConsoleSession session, String payload);

    /**
     * 获取类型
     * @return
     */
    String getType();
}
