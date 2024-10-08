package com.egrand.sweetdata.kettle.server.trans;

import com.egrand.sweetdata.kettle.vo.ExecutorParam;
import org.pentaho.di.ExecutionConfiguration;
import org.pentaho.di.core.exception.KettleException;

public interface Executor {

    /**
     * 启动脚本
     * @param executionConfiguration 执行配置
     * @param executorParam 执行参数
     * @throws KettleException
     */
    void start(ExecutionConfiguration executionConfiguration, ExecutorParam executorParam) throws KettleException;

    /**
     * 停止运行脚本
     */
    void stop();

    /**
     * 暂停或者恢复脚本
     */
    void pauseResume();

    /**
     * 是否初始化
     * @return
     */
    boolean isInitialized();

    /**
     * 是否运行
     * @return
     */
    boolean isRunning();

    /**
     * 是否暂停
     * @return
     */
    boolean isPausing();
}
