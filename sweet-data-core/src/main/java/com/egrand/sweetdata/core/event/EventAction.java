package com.egrand.sweetdata.core.event;

/**
 * 事件动作
 */
public enum EventAction {
	/**
	 * 脚本运行开始
	 */
	SCRIPT_START,
	/**
	 * 脚本运行结束
	 */
	SCRIPT_STOP,
	/**
	 * 脚本运行失败
	 */
	SCRIPT_FAILED,
	/**
	 * 脚本运行失败重试
	 */
	SCRIPT_FAILED_RETRY
}
