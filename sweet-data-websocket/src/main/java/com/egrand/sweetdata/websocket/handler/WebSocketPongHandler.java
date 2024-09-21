package com.egrand.sweetdata.websocket.handler;

import com.egrand.sweetdata.websocket.ConsoleSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * WebSocket
 */
@Component
@Slf4j
public class WebSocketPongHandler implements WebSocketHandler {

    @Override
    public boolean handle(ConsoleSession session, String payload) {
        session.setActivateTime(System.currentTimeMillis());
        return true;
    }

    @Override
    public String getType() {
        return "pong";
    }
}
