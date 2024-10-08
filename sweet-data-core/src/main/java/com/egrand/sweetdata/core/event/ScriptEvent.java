package com.egrand.sweetdata.core.event;

import com.egrand.sweetdata.core.dto.TransExecutorStepDTO;

import java.util.Date;
import java.util.List;

/**
 * 脚本事件
 */
public class ScriptEvent extends SweetEvent {

	/**
	 * 脚本ID
	 */
	private String scriptId;

	/**
	 * 执行时间
	 */
	private Date executeTime;

	/**
	 * 下次执行时间
	 */
	private Date nextExecuteTime;

	/**
	 * 执行的步骤集合
	 */
	private List<TransExecutorStepDTO> executorSteps;

	/**
	 * 运行日志
	 */
	private String logText;

	public ScriptEvent(String type, EventAction action, String scriptId, Date executeTime) {
		super(type, action);
		this.scriptId = scriptId;
		this.executeTime = executeTime;
	}

	public ScriptEvent(String type, EventAction action, String scriptId,
					   Date executeTime, Date nextExecuteTime, String logText,
					   List<TransExecutorStepDTO> executorSteps) {
		super(type, action);
		this.scriptId = scriptId;
		this.executeTime = executeTime;
		this.nextExecuteTime = nextExecuteTime;
		this.logText = logText;
		this.executorSteps = executorSteps;
	}

	public ScriptEvent(String type, EventAction action, String scriptId,
					   Date executeTime, Date nextExecuteTime, String logText) {
		super(type, action);
		this.scriptId = scriptId;
		this.executeTime = executeTime;
		this.nextExecuteTime = nextExecuteTime;
		this.logText = logText;
	}

	public ScriptEvent(String type, EventAction action, String scriptId, String logText) {
		super(type, action);
		this.scriptId = scriptId;
		this.logText = logText;
	}

	public String getScriptId() {
		return scriptId;
	}

	public void setScriptId(String scriptId) {
		this.scriptId = scriptId;
	}

	public Date getExecuteTime() {
		return executeTime;
	}

	public void setExecuteTime(Date executeTime) {
		this.executeTime = executeTime;
	}

	public Date getNextExecuteTime() {
		return nextExecuteTime;
	}

	public void setNextExecuteTime(Date nextExecuteTime) {
		this.nextExecuteTime = nextExecuteTime;
	}

	public String getLogText() {
		return logText;
	}

	public void setLogText(String logText) {
		this.logText = logText;
	}

	public List<TransExecutorStepDTO> getExecutorSteps() {
		return executorSteps;
	}

	public void setExecutorSteps(List<TransExecutorStepDTO> executorSteps) {
		this.executorSteps = executorSteps;
	}
}
