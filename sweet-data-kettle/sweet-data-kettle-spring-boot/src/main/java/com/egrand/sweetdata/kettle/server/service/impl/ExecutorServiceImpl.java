package com.egrand.sweetdata.kettle.server.service.impl;

import com.egrand.sweetdata.core.utils.FileUtil;
import com.egrand.sweetdata.kettle.dto.ExecutorDTO;
import com.egrand.sweetdata.kettle.dto.TransExecutorStepDTO;
import com.egrand.sweetdata.kettle.exception.ExecuteException;
import com.egrand.sweetdata.kettle.model.Result;
import com.egrand.sweetdata.kettle.server.service.ExecuteCallback;
import com.egrand.sweetdata.kettle.server.service.ExecutorService;
import com.egrand.sweetdata.kettle.server.service.executor.Executor;
import com.egrand.sweetdata.kettle.server.service.executor.JobExecutor;
import com.egrand.sweetdata.kettle.server.service.executor.TransExecutor;
import com.egrand.sweetdata.kettle.server.service.executor.TransPreview;
import com.egrand.sweetdata.kettle.server.service.log.LogBrowser;
import com.egrand.sweetdata.kettle.utils.StatusCode;
import com.egrand.sweetdata.kettle.vo.ExecutorParam;
import lombok.extern.slf4j.Slf4j;
import org.pentaho.di.base.AbstractMeta;
import org.pentaho.di.core.ProgressNullMonitorListener;
import org.pentaho.di.core.exception.KettleException;
import org.pentaho.di.core.exception.KettleMissingPluginsException;
import org.pentaho.di.core.exception.KettleXMLException;
import org.pentaho.di.core.logging.LogLevel;
import org.pentaho.di.job.JobExecutionConfiguration;
import org.pentaho.di.job.JobMeta;
import org.pentaho.di.repository.AbstractRepository;
import org.pentaho.di.repository.RepositoryDirectoryInterface;
import org.pentaho.di.trans.TransExecutionConfiguration;
import org.pentaho.di.trans.TransMeta;
import org.pentaho.di.trans.step.BaseStepData;
import org.pentaho.di.trans.step.StepInterface;
import org.pentaho.di.trans.step.StepMetaDataCombi;
import org.pentaho.di.trans.step.StepStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 转换执行实现
 */
@Slf4j
@Service
public class ExecutorServiceImpl implements ExecutorService {
    /**
     * 存放执行器对象的map
     */
    private final ConcurrentHashMap<String, Executor> executorMap = new ConcurrentHashMap<>();
    /**
     * 刷新频率，单位：毫秒
     */
    @Value("${dp.project.execute.refreshRateMs:800}")
    private int refreshRateMs;
    @Value("${kettle.engine.name:Pentaho local}")
    private String engineName;

    @Override
    public boolean pauseResume(String executorId) {
        //TODO 要处理暂停的最大超时时间
        Executor executor = executorMap.get(executorId);
        if (executor != null) {
            executor.pauseResume();
            boolean pausing = executor.isPausing();
            log.info("暂停或者恢复执行器，执行器ID:{},isPausing:{}", executorId, pausing);
            return pausing;
        }
        return false;
    }

    @Override
    public boolean stop(String executorId) {
        Executor executor = executorMap.get(executorId);
        if (executor == null) {
            log.info("执行器不存在，执行器ID:{}", executorId);
            return false;
        } else {
            log.info("手动停止执行器，执行器ID:{}", executorId);
            executor.stop();
            return true;
        }
    }

    @Override
    public boolean checkExists(String executorId) {
        return executorMap.containsKey(executorId);
    }

    @Async("asyncTaskExecutor")
    @Override
    public void asyncExecuteByFile(String fullPathName, ExecutorParam executorParam
            , ExecuteCallback executeCallback) throws KettleXMLException, KettleMissingPluginsException {
        executeByFile(fullPathName, executorParam, executeCallback);
    }

    @Override
    public void executeByFile(String fullPathName, ExecutorParam executorParam
            , ExecuteCallback executeCallback) throws KettleXMLException, KettleMissingPluginsException {
        // 构建Meta对象
        AbstractMeta meta;
        switch (executorParam.getScriptType()) {
            case TRANS:
                meta = new TransMeta(FileUtil.replaceSeparator(fullPathName));
                break;
            case JOB:
                meta = new JobMeta(FileUtil.replaceSeparator(fullPathName), null);
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + executorParam.getScriptType().getCode());
        }
        execute(meta, executorParam, executeCallback);
    }

    @Async("asyncTaskExecutor")
    @Override
    public void asyncExecuteByRepository(String repPath, String fileName, ExecutorParam executorParam,
                                         ExecuteCallback executeCallback) throws KettleException {
        executeByRepository(repPath, fileName, executorParam, executeCallback);
    }

    @Override
    public void executeByRepository(String repPath, String fileName, ExecutorParam executorParam,
                                    ExecuteCallback executeCallback) throws KettleException {
        AbstractRepository rep = executorParam.getRep();
        // 根据相对目录地址获取ktr所在目录信息
        RepositoryDirectoryInterface rdi = rep.loadRepositoryDirectoryTree().findDirectory(FileUtil.getParentPath(repPath));
        // 在指定资源库的目录下找到要执行的转换
        AbstractMeta meta;
        switch (executorParam.getScriptType()) {
            case TRANS:
                meta = rep.loadTransformation(fileName, rdi, new ProgressNullMonitorListener(), true, null);
                break;
            case JOB:
                meta = rep.loadJob(fileName, rdi, new ProgressNullMonitorListener(), null);
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + executorParam.getScriptType().getCode());
        }
        execute(meta, executorParam, executeCallback);
    }

    private void execute(AbstractMeta meta, ExecutorParam executorParam, ExecuteCallback executeCallback) {
        executorParam.setStartTime(new Date());
        final String executorId = executorParam.getExecutorId();
        Executor executor = null;
        try {
            // 执行
            executor = execute(executorId, meta, executorParam, executeCallback);
        } catch (ExecuteException e) {
            // 响应错误信息
            final TransExecutor transExecutor = (TransExecutor) e.getExecutor();
            final List<TransExecutorStepDTO> stepDTOS = buildStepStatus(transExecutor);
            responseError(executorParam, executeCallback, executorId
                    , new LogBrowser(transExecutor).getRealTimeLog()
                    , stepDTOS);

        } catch (Exception e) {
            log.error("执行发生错误", e);
            responseError(executorParam, executeCallback, executorId, "转换执行失败：\n" + e.getMessage(), null);
        } finally {
            // 删除map缓存，并停止执行器
            executorMap.remove(executorId);
        }
    }

    /**
     * 执行
     *
     * @param executorId 执行器编号
     * @param meta transMeta对象
     * @param executorParam 执行参数
     * @param executeCallback 项目执行回调
     * @return 执行器
     */
    private Executor execute(String executorId, AbstractMeta meta, ExecutorParam executorParam
            , ExecuteCallback executeCallback) throws Exception {
        // 启动转换
        Executor executor;
        switch (executorParam.getScriptType()) {
            case TRANS:
                executor = startTrans(meta, executorParam);
                break;
            case JOB:
                executor = startJob(meta, executorParam);
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + executorParam.getScriptType().getCode());
        }
        // 将TransExecutor添加到map中保存
        executorMap.put(executorId, executor);
        // 日志浏览器
        LogBrowser logBrowser = new LogBrowser(executor);
        // 循环发送运行状态
        while (!executor.isFinishedOrStopped()) {
            Result<ExecutorDTO, Object> result;
            switch (executorParam.getScriptType()) {
                case TRANS:
                    // 根据步骤名称，构建步骤状态
                    List<TransExecutorStepDTO> executorSteps = buildStepStatus((TransExecutor) executor);
                    // 构建消息对象
                    result = Result.success(ExecutorDTO.builder()
                            .executorId(executorId)
                            .requestId(executorParam.getRequestId())
                            .executorSteps(executorSteps)
                            .errors(executor.getErrors())
                            // 获取实时日志
                            .log(logBrowser.getRealTimeLog()).build());
                    break;
                case JOB:
                    // 构建消息对象
                    result = Result.success(ExecutorDTO.builder()
                            .executorId(executorId)
                            .requestId(executorParam.getRequestId())
                            .errors(executor.getErrors())
                            // 获取实时日志
                            .log(logBrowser.getRealTimeLog()).build());
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + executorParam.getScriptType().getCode());
            }
            // 回调消息
            executeCallback.onMessage(result);
            try {
                TimeUnit.MILLISECONDS.sleep(refreshRateMs);
            } catch (InterruptedException e) {
                log.error("execute InterruptedException.");
                break;
            }
        }
        Result<ExecutorDTO, Object> result;
        switch (executorParam.getScriptType()) {
            case TRANS:
                //构建所有步骤状态
                final List<TransExecutorStepDTO> executorSteps = buildStepStatus((TransExecutor) executor);
                // 构建消息对象
                result = Result.success(
                        ExecutorDTO.builder()
                                .executorId(executorId)
                                .requestId(executorParam.getRequestId())
                                .executorSteps(executorSteps)
                                .errors(executor.getErrors())
                                .finished(true)
                                // 获取实时日志
                                .log(logBrowser.getRealTimeLog()).build());
                break;
            case JOB:
                result = Result.success(
                        ExecutorDTO.builder()
                                .executorId(executorId)
                                .requestId(executorParam.getRequestId())
                                .errors(executor.getErrors())
                                .finished(true)
                                // 获取实时日志
                                .log(logBrowser.getRealTimeLog()).build());
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + executorParam.getScriptType());
        }
        // 回调消息
        executeCallback.onMessage(result);
        log.info("项目执行完成，执行器id:{}", executorId);
        return executor;
    }

    /**
     * 启动转换
     *
     * @param meta TransMeta对象
     * @param executorParam 执行参数
     * @return TransExecutor
     */
    private Executor startTrans(AbstractMeta meta, ExecutorParam executorParam) throws Exception {
        TransExecutionConfiguration executionConfiguration = new TransExecutionConfiguration();
        // 设置默认值以便运行配置可以正确设置
        executionConfiguration.setExecutingLocally(true);
        executionConfiguration.setExecutingRemotely(false);
        executionConfiguration.setExecutingClustered(false);

        // 日志级别
        LogLevel logLevel = LogLevel.getLogLevelForCode(executorParam.getLogLevel());

        // 不启用安全模式
        executionConfiguration.setSafeModeEnabled(executorParam.isSafeModeEnabled());
        executionConfiguration.getUsedVariables((TransMeta) meta);
        executionConfiguration.setLogLevel(logLevel);

        // 默认设置本地引擎执行
        executionConfiguration.setRunConfiguration(engineName);

        //设置命令参数
        executionConfiguration.setVariables(executorParam.getVariables());

        executionConfiguration.setParams(executorParam.getVariables());

        // 创建执行器
        TransExecutor transExecutor = new TransExecutor((TransMeta) meta);

        try {
            //启动转换
            transExecutor.start(executionConfiguration, executorParam);

        } catch (Exception e) {
            log.error("启动转换失败", e);
            // 获取步骤日志
            throw new ExecuteException(transExecutor);
        }

        return transExecutor;
    }

    /**
     * 启动工作
     *
     * @param meta JobMeta对象
     * @param executorParam 执行参数
     * @return JobExecutor
     */
    private Executor startJob(AbstractMeta meta, ExecutorParam executorParam) throws Exception {
        JobExecutionConfiguration executionConfiguration = new JobExecutionConfiguration();
        // 设置默认值以便运行配置可以正确设置
        executionConfiguration.setExecutingLocally(true);
        executionConfiguration.setExecutingRemotely(false);
        //executionConfiguration.setExecutingClustered(false);

        // 日志级别
        LogLevel logLevel = LogLevel.getLogLevelForCode(executorParam.getLogLevel());

        // 不启用安全模式
        executionConfiguration.setSafeModeEnabled(executorParam.isSafeModeEnabled());
        executionConfiguration.getUsedVariables((JobMeta) meta);
        executionConfiguration.setLogLevel(logLevel);

        // 默认设置本地引擎执行
        executionConfiguration.setRunConfiguration(engineName);

        //设置命令参数
        executionConfiguration.setVariables(executorParam.getVariables());

        executionConfiguration.setParams(executorParam.getVariables());

        // 创建执行器
        JobExecutor jobExecutor = new JobExecutor((JobMeta) meta);

        try {
            //启动转换
            jobExecutor.start(executionConfiguration, executorParam);

        } catch (Exception e) {
            log.error("启动转换失败", e);
            // 获取步骤日志
            throw new ExecuteException(jobExecutor);
        }

        return jobExecutor;
    }

    /**
     * 构建所有步骤状态
     *
     * @param transExecutor TransExecutor
     * @return ArrayList
     */
    private List<TransExecutorStepDTO> buildStepStatus(TransExecutor transExecutor) {
        if (transExecutor == null || transExecutor.getTrans() == null) {
            return null;
        }

        final List<StepMetaDataCombi> steps = transExecutor.getTrans().getSteps();
        final TransPreview transPreview = transExecutor.getTransPreview();

        List<TransExecutorStepDTO> executorSteps = new ArrayList<>(steps.size());

        // 循环步骤
        for (StepMetaDataCombi stepMetaDataCombi : steps) {
            final StepInterface step = stepMetaDataCombi.step;

            // 创建步骤状态对象
            StepStatus stepStatus = new StepStatus(step);
            // 构建步骤信息
            final String stepname = step.getStepname();

            // 处理预览数据
            List<String[]> preViewData = null;
            List<String> previewFieldNames = null;
            if (step.getStatus() == BaseStepData.StepExecutionStatus.STATUS_FINISHED) {
                preViewData = transPreview.getData(stepname);
                previewFieldNames = transPreview.getFieldNames(stepname);
                // 清理掉预览数据
                transPreview.remove(stepname);
            }

            final TransExecutorStepDTO executorStep = TransExecutorStepDTO.builder()
                    .stepName(stepname)
                    .copy(stepStatus.getCopy())
                    .priority(stepStatus.getPriority())
                    .linesInput(stepStatus.getLinesInput())
                    .linesOutput(stepStatus.getLinesOutput())
                    .linesRead(stepStatus.getLinesRead())
                    .linesOutput(stepStatus.getLinesOutput())
                    .linesUpdated(stepStatus.getLinesUpdated())
                    .linesRejected(stepStatus.getLinesRejected())
                    .stepExecutionStatus(step.getStatus().name())
                    .statusDescription(stepStatus.getStatusDescription())
                    .seconds(stepStatus.getSeconds())
                    .speed(stepStatus.getSpeed())
                    .previewRows(preViewData)
                    .previewFieldNames(previewFieldNames)
                    .errors(stepStatus.getErrors()).build();

            executorSteps.add(executorStep);
        }

        return executorSteps;
    }

    private void responseError(ExecutorParam executorParam, ExecuteCallback executeCallback, String executorId
            , String log, List<TransExecutorStepDTO> stepDTOS) {
        // 构建消息对象
        Result result = Result.fail(StatusCode.CODE_10010.getCode()
                , ExecutorDTO.builder()
                        .requestId(executorParam.getRequestId())
                        .executorId(executorId)
                        .finished(true)
                        .executorSteps(stepDTOS)
                        // 获取实时日志
                        .log(log).build(), "");
        // 回调消息
        executeCallback.onMessage(result);
        // 删除map缓存，并停止执行器
        Executor executor = executorMap.remove(executorId);
        if (executor != null) {
            executor.stop();
        }
    }

}
