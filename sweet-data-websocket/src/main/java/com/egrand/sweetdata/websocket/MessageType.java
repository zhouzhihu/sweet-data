package com.egrand.sweetdata.websocket;

/**
 * 消息类型
 */
public enum MessageType {
	/**
	 * WebSocket启动
	 */
	ON_START,
	/**
	 * WebSocket连接成功
	 */
	ON_CONNECTION,
	/**
	 * WebSocket连接断开
	 */
	ON_LEAVE,
	/**
	 * 设备状态
	 */
	MACHINE_STATE,
	/**
	 * 控制器子设备状态
	 */
	CONTROL_DEVICE_STATE,
	/**
	 * 人脸识别结果发送
	 */
	RECORD_VERIFACE,
	/**
	 * 刷卡
	 */
	CP,
	/**
	 * 设置图片
	 */
	IMAGE,
	/**
	 * 登录结果
	 */
	LOGIN_RESPONSE,
	/**
	 * ping
	 */
	PING,
	/**
	 * 摄像枪
	 */
	CAMERA,
	/**
	 * 消息
	 */
	MSG,
	/**
	 * 错误
	 */
	ERROR,


	/* C -> S message */
	/* 设置断点 */
	SET_BREAKPOINT,
	/* 恢复断点 */
	RESUME_BREAKPOINT,
	/* 登录 */
	LOGIN,
	/* 设置当前所在文件 */
	SET_FILE_ID,
	/* PONG */
	PONG,


	/* S <-> S -> C message*/
	/* 获取当前在线用户 */
	SEND_ONLINE

}
