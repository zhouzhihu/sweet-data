package com.egrand.sweetdata.core.provider;

import org.springframework.context.ApplicationContext;

/**
 * 提供者初始化接口
 */
public interface Initializer {
    /**
     * 初始化
     * @param applicationContext
     */
    void init(ApplicationContext applicationContext);
}
