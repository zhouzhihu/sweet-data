package com.egrand.sweetdata.websocket.handler;

import com.egrand.sweetdata.websocket.ConsoleSession;
import com.egrand.sweetdata.websocket.WebSocketSessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;

/**
 * WebSocket 分发器
 */
public class WebSocketDispatcher extends TextWebSocketHandler {

	private static final Logger logger = LoggerFactory.getLogger(WebSocketDispatcher.class);

	private final String instanceId;

	private ApplicationContext applicationContext;

	public WebSocketDispatcher(ApplicationContext applicationContext, String instanceId) {
		this.applicationContext = applicationContext;
		this.instanceId = instanceId;
		WebSocketSessionManager.setInstanceId(instanceId);
	}

	private boolean findHandleAndInvoke(ConsoleSession session, String payload) {
		int index = payload.indexOf(",");
		String msgType = index == -1 ? payload : payload.substring(0, index);
		Map<String, WebSocketHandler> handlerMap = this.applicationContext.getBeansOfType(WebSocketHandler.class);
		WebSocketHandler webSocketHandler = handlerMap.values().stream().filter(p -> p.getType().equalsIgnoreCase(msgType)).findFirst().orElse(null);
		if (null != webSocketHandler)
			return webSocketHandler.handle(session, payload);
		return false;
	}

	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
		ConsoleSession mcsession = ConsoleSession.from(session);
		WebSocketSessionManager.remove(mcsession);
		ConsoleSession.remove(session);
	}

	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage message) {
		ConsoleSession consoleSession = ConsoleSession.from(session);
		boolean returnValue = findHandleAndInvoke(consoleSession, message.getPayload());
	}
}
