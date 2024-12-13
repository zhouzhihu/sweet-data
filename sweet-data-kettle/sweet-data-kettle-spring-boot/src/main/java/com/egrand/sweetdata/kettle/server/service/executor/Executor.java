package com.egrand.sweetdata.kettle.server.service.executor;

import com.egrand.sweetdata.core.dto.TransExecutorStepDTO;
import com.egrand.sweetdata.kettle.vo.ExecutorParam;
import org.pentaho.di.ExecutionConfiguration;
import org.pentaho.di.core.exception.KettleException;
import org.pentaho.di.core.logging.LogParentProvidedInterface;

import java.util.List;
import java.util.Map;

public interface Executor extends LogParentProvidedInterface {

    /**
     * 启动脚本
     * @param executionConfiguration 执行配置
     * @param executorParam 执行参数
     * @throws KettleException
     */
    void start(ExecutionConfiguration executionConfiguration, ExecutorParam executorParam) throws KettleException;

    /**
     * 获取转换执行的所有步骤
     * @return 返回Map对象，key为转换名称，value为该转换执行步骤
     */
    Map<String, List<TransExecutorStepDTO>> getTransStepMap();

    /**
     * 停止运行脚本
     */
    void stop();

    /**
     * 判断是否完成或停止
     * @return
     */
    boolean isFinishedOrStopped();

    /**
     * 获取错误个数
     * @return
     */
    int getErrors();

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
