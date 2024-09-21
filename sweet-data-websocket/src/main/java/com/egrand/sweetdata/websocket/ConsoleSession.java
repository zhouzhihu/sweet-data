package com.egrand.sweetdata.websocket;

import com.egrand.sweetdata.websocket.utils.Constants;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConsoleSession {

	private static final Map<String, ConsoleSession> cached = new ConcurrentHashMap<>();

	/**
	 * 登录用户ID
	 */
	private String key;

	private WebSocketSession webSocketSession;

	private final Map<String, Object> attributes = new HashMap<>();

	private long activateTime = System.currentTimeMillis();

	private long timeout;

	public ConsoleSession(WebSocketSession webSocketSession) {
		this.webSocketSession = webSocketSession;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
		setAttribute(Constants.WEBSOCKET_ATTRIBUTE_USER_ID, key);
	}

	public WebSocketSession getWebSocketSession() {
		return webSocketSession;
	}

	public boolean writeable() {
		return webSocketSession != null && webSocketSession.isOpen();
	}

	public static ConsoleSession from(WebSocketSession session) {
		ConsoleSession consoleSession = cached.get(session.getId());
		if (consoleSession == null) {
			consoleSession = new ConsoleSession(session);
			cached.put(session.getId(), consoleSession);
		}
		return consoleSession;
	}

	public static void remove(WebSocketSession session) {
		cached.remove(session.getId());
	}

	public Object getAttribute(String key){
		return attributes.get(key);
	}

	public void setAttribute(String key, Object value){
		attributes.put(key, value);
	}

	public Map<String, Object> getAttributes(){
		return attributes;
	}

	public long getActivateTime() {
		return activateTime;
	}

	public void setActivateTime(long activateTime) {
		this.activateTime = activateTime;
	}

	public void close(){
		if(this.webSocketSession != null){
			try {
				this.webSocketSession.close(CloseStatus.SESSION_NOT_RELIABLE);
			} catch (Exception ignored) {

			}
			this.webSocketSession = null;
		}
	}

	public long getTimeout() {
		return timeout;
	}

	public void setTimeout(long timeout) {
		this.timeout = timeout;
	}
}
