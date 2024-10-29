package com.egrand.sweetdata.api.service;

import java.util.Map;

/**
 * Sweet API执行器
 */
public interface SweetApiExecutor {

    /**
     * 执行脚本
     * @param script 脚本
     * @param <T>
     * @return
     * @throws Exception
     */
    <T> T execute(String script) throws Exception;

    /**
     * 执行带上下文脚本
     * @param script 脚本
     * @param context 上下文参数
     * @param <T>
     * @return
     * @throws Exception
     */
    <T> T execute(String script, Map<String, Object> context) throws Exception;
}
