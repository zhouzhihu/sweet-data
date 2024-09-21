package com.egrand.sweetdata.websocket.handler;

import cn.hutool.core.util.StrUtil;
import com.egrand.sweetdata.websocket.ConsoleSession;
import com.egrand.sweetdata.websocket.MessageType;
import com.egrand.sweetdata.websocket.WebSocketSessionManager;
import com.egrand.sweetdata.websocket.utils.Constants;
import com.egrand.sweetdata.websocket.utils.IpUtils;
import com.egrand.sweetdata.websocket.utils.WebSocketUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * WebSocket登录处理
 */
@Component
@Slf4j
public class WebSocketLoginHandler implements WebSocketHandler {

    /**
     * 处理websocket登录
     * @param session session
     * @param payload 内容，用逗号隔开,格式为：login,[关键字]
     * @return
     */
    @Override
    public boolean handle(ConsoleSession session, String payload) {
        Object[] returnValues = WebSocketUtils.serializeMessage(payload, new Class[]{String.class});
        if (returnValues.length != 1) {
            log.error("参数格式不正确，格式为：login,关键字");
            session.close();
            return false;
        }
        String key = returnValues[0].toString();
        if(WebSocketSessionManager.getSession(key) != null) {
            log.error("已经存在该编码[{}]的客户端", key);
            session.close();
            return false;
        }
        session.setKey(key);
        String ip = Optional.ofNullable(session.getWebSocketSession().getRemoteAddress()).map(it -> it.getAddress().getHostAddress()).orElse("unknown");
        HttpHeaders headers = session.getWebSocketSession().getHandshakeHeaders();
        ip = IpUtils.getRealIP(ip, headers::getFirst, null);
        session.setAttribute(Constants.WEBSOCKET_ATTRIBUTE_USER_IP, StrUtil.isBlank(ip) ? "unknown" : ip);
        session.setActivateTime(System.currentTimeMillis());
        synchronized (WebSocketLoginHandler.class) {
            WebSocketSessionManager.add(session);
        }
        WebSocketSessionManager.sendBySession(session,
                WebSocketSessionManager.buildMessage(MessageType.LOGIN_RESPONSE, "success", session.getAttributes()));
        return true;
    }

    @Override
    public String getType() {
        return "login";
    }

}
