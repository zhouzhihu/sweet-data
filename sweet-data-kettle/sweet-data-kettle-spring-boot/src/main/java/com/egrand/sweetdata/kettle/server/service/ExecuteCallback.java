package com.egrand.sweetdata.kettle.server.service;

import com.egrand.sweetdata.core.interceptor.ResultBody;

/**
 * 项目执行回调
 */
public interface ExecuteCallback {

    /**
     * 执行器轮询调用此方法，传递执行状态
     *
     * @param result 返回结果
     */
    void onMessage(ResultBody result);

}
