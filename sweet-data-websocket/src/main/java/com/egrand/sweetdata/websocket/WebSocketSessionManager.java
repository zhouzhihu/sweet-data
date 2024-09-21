package com.egrand.sweetdata.websocket;

import cn.hutool.core.util.StrUtil;
import com.egrand.sweetdata.websocket.utils.JsonUtils;
import org.springframework.web.socket.TextMessage;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class WebSocketSessionManager {

	private static final Map<String, ConsoleSession> SESSIONS = new ConcurrentHashMap<>();

	private static String instanceId;

	private static final int KEEPALIVE_TIMEOUT = 60 * 1000;

	private static final int CHECK_INTERVAL = 20000;

	static {
		// 60秒检测一次是否在线
		new ScheduledThreadPoolExecutor(1, r -> new Thread(r, "sweet-data-websocket-clean-task")).scheduleAtFixedRate(WebSocketSessionManager::checkSession, CHECK_INTERVAL, CHECK_INTERVAL, TimeUnit.MILLISECONDS);
	}

	public static void add(ConsoleSession session) {
		SESSIONS.put(session.getKey(), session);
	}

	public static void remove(ConsoleSession session) {
		if (session.getKey() != null) {
			remove(session.getKey());
		}
	}

	public static void remove(String sessionId) {
		SESSIONS.remove(sessionId);
	}

	public static ConsoleSession getSession(String key) {
		return SESSIONS.get(key);
	}

	public static Collection<ConsoleSession> getSessions() {
		return SESSIONS.values();
	}

	public static void sendToAll(MessageType messageType, Object... values) {
		String content = buildMessage(messageType, values);
		sendToAll(content);
	}

	private static void sendToAll(String content) {
		getSessions().stream().filter(ConsoleSession::writeable).forEach(session -> sendBySession(session, content));
	}

	/**
	 * 向用户发送消息
	 * @param key 关键字
	 * @param message 消息
	 */
	public static void send(String key, String message) {
		getSessions().stream().filter(ConsoleSession::writeable).forEach(session -> {
			if (StrUtil.isNotEmpty(session.getKey()) && session.getKey().equals(key)) {
				sendBySession(session, message);
			}
		});
	}

	public static void sendBySession(ConsoleSession session, String content) {
		try {
			if (session != null) {
				synchronized (session.getKey()) {
					session.getWebSocketSession().sendMessage(new TextMessage(content));
				}
			}
		} catch (Exception e) {
			if (null != session)
				session.close();
		}
	}

	public static String buildMessage(MessageType messageType, Object... values) {
		StringBuilder builder = new StringBuilder(messageType.name().toLowerCase());
		if (values != null) {
			for (int i = 0, len = values.length; i < len; i++) {
				builder.append("#");
				Object value = values[i];
				if (i + 1 < len || value instanceof CharSequence || value instanceof Number) {
					builder.append(value);
				} else {
					builder.append(JsonUtils.toJsonString(value));
				}
			}
		}
		return builder.toString();
	}

	public static List<Map<String, Object>> getOnlineUsers() {
		return WebSocketSessionManager.getSessions().stream()
				.map(ConsoleSession::getAttributes)
				.collect(Collectors.toList());
	}

	public static void setInstanceId(String instanceId) {
		WebSocketSessionManager.instanceId = instanceId;
	}

	public static void checkSession() {
		try {
			long activateTime = System.currentTimeMillis() - KEEPALIVE_TIMEOUT;
			SESSIONS.entrySet().stream()
					.peek(it -> WebSocketSessionManager.sendBySession(it.getValue(), WebSocketSessionManager.buildMessage(MessageType.PING)))
					.filter(it -> it.getValue().getActivateTime() < activateTime)
					.collect(Collectors.toList())
					.forEach(entry -> entry.getValue().close());
		} catch (Exception ignored) {
		}
	}

}
