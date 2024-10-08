package com.egrand.sweetdata.kettle.server.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 配置在yml文件中的常量数据
 */
@ConfigurationProperties(prefix = "sweet.kettle.async.executor")
@Data
public class SweetKettleExecutePoolProperties {

	/**
	 * 核心线程数：线程池创建时候初始化的线程数
	 */
	private int corePoolSize;

	/**
	 * 最大线程数：线程池最大的线程数，只有在缓冲队列满了之后才会申请超过核心线程数的线程
	 */
	private int maxPoolSize;

	/**
	 * 缓冲队列：用来缓冲执行任务的队列
	 */
	private int queueCapacity;

	/**
	 * 允许线程的空闲时间60秒：当超过了核心线程出之外的线程在空闲时间到达之后会被销毁
	 */
	private int keepAliveSeconds;
}
