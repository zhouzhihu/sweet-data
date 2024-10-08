package com.egrand.sweetdata.kettle.server.service.executor;

import com.egrand.sweetdata.kettle.bean.SystemVariablesBean;
import com.egrand.sweetdata.kettle.server.properties.SystemVariableProperties;
import com.egrand.sweetdata.kettle.utils.AviatorUtils;
import com.egrand.sweetdata.kettle.variable.EngineSystemVariables;
import com.egrand.sweetdata.kettle.vo.ExecutorParam;
import org.pentaho.di.ExecutionConfiguration;
import org.pentaho.di.core.Const;
import org.pentaho.di.core.exception.KettleException;
import org.pentaho.di.core.logging.*;
import org.pentaho.di.i18n.BaseMessages;
import org.pentaho.di.job.Job;
import org.pentaho.di.job.JobAdapter;
import org.pentaho.di.job.JobMeta;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;


/**
 * 转换执行器
 */
public class JobExecutor implements Executor {
    private static Class<?> PKG = JobExecutor.class;

    private final JobMeta jobMeta;

    private Job job;

    /**
     * 数据源ID
     */
    private String datasourceId;

    /**
     * 是否初始化
     */
    private boolean initialized;

    /**
     * 运行中
     */
    private boolean running;

    /**
     * 停止中
     */
    private boolean halting;

    /**
     * 暂停中
     */
    private boolean pausing;

    /**
     * 转换运行完成
     */
    private AtomicBoolean jobFinished = new AtomicBoolean(false);

    /**
     * 工作启动时间
     */
    private Date startDate = new Date();

    public JobExecutor(JobMeta jobMeta) {
        this.jobMeta = jobMeta;
    }

    @Override
    public synchronized void start(ExecutionConfiguration executionConfiguration, ExecutorParam executorParam) throws KettleException {
        jobFinished.set(false);

        if (job == null || !running) {
            startDate = new Date();
            // Set the requested logging level..
            //
            DefaultLogLevel.setLogLevel(executionConfiguration.getLogLevel());

            jobMeta.injectVariables(executionConfiguration.getVariables());

            // 优先设置系统变量，这样可以保证用户执行的时候运行覆盖系统默认参数
            final SystemVariableProperties systemVariableProperties = EngineSystemVariables.getInstance().getSystemVariableProperties();
            if (systemVariableProperties != null) {
                final List<SystemVariablesBean> systemVariables = systemVariableProperties.getSystemVariables();
                if (systemVariables != null && !systemVariables.isEmpty()) {
                    for (SystemVariablesBean systemVariable : systemVariables) {
                        // 执行表达式取值
                        String value = Const.NVL(AviatorUtils.execute(systemVariable.getExpression()), "");
                        jobMeta.setParameterValue(systemVariable.getName(), value);
                        jobMeta.setVariable(systemVariable.getName(), value);
                    }
                }
            }

            // Set the named parameters
            Map<String, String> paramMap = executionConfiguration.getParams();
            Set<String> keys = paramMap.keySet();
            for (String key : keys) {
                jobMeta.setParameterValue(key, Const.NVL(paramMap.get(key), ""));
            }

            jobMeta.activateParameters();

            // Also make sure to clear the log entries in the central log store & registry
            //
            if (job != null) {
                KettleLogStore.discardLines(job.getLogChannelId(), true);
            }

            //  创建Job
            job = new Job(executorParam.getRep(), jobMeta);
            job.setLogLevel(executionConfiguration.getLogLevel());
            if (job != null) {
                job.getLogChannel().logBasic("正在启动工作");
                job.setGatheringMetrics(executionConfiguration.isGatheringMetrics());
                // 预处理脚本
                prepareExecution();
                // 启动工作
                startJob();
                job.getLogChannel().logBasic("已开始执行工作");
            }
        }
    }

    @Override
    public void stop() {
        if ((running && !halting)) {
            halting = true;
            job.stopAll();
            job.getLogChannel().logMinimal(BaseMessages.getString(PKG, "脚本处理已停止。"));

            running = false;
            initialized = false;
            halting = false;

            jobMeta.setInternalKettleVariables(); // set the original vars back as they may be changed by a mapping
        }
    }

    @Override
    public synchronized void pauseResume() {
//        if (running) {
//            // Get the pause toolbar item
//            //
//            if (!pausing) {
//                pausing = true;
//                job.pauseRunning();
//            } else {
//                pausing = false;
//                job.resumeRunning();
//            }
//        }
    }

    /**
     * 预处理工作
     */
    private void prepareExecution() throws KettleException {
        initialized = true;
    }

    /**
     * 检查启动线程状态
     */
    private synchronized void startJob() {
        if (initialized && !running && job != null) {
            startThreads();
        }
    }

    /**
     * 启动线程
     */
    private synchronized void startThreads() {
        running = true;
        try {
            // Add a listener to the job.
            // If the job is done, we want to do the end processing, etc.
            //
            job.addJobListener(new JobAdapter() {
                @Override
                public void jobFinished(Job job) {
                    jobFinished.set(true);
                    job.getLogChannel().logBasic("工作执行完成，耗时{0}秒", (System.currentTimeMillis() - startDate.getTime()) / 1000);
                }
            });
            job.start();
        } catch (Exception e) {
            // 线程启动失败，停止所有作业
            job.stopAll();
            job.getLogChannel().logError("启动步骤线程时出错。", e);
        }
    }

    public JobMeta getJobMeta() {
        return jobMeta;
    }

    public Job getJob() {
        return job;
    }

    @Override
    public boolean isInitialized() {
        return initialized;
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    public boolean isHalting() {
        return halting;
    }

    @Override
    public boolean isPausing() {
        return pausing;
    }

    @Override
    public boolean isFinishedOrStopped() {
        // 先判断转换是否完成
        if (jobFinished.get()) {
            return true;
        } else {
            // 如果工作已经停止，则返回
            return job.isStopped();
        }
    }

    @Override
    public int getErrors() {
        return this.getJob().getErrors();
    }

    @Override
    public HasLogChannelInterface getLogChannelProvider() {
        return new HasLogChannelInterface() {
            @Override
            public LogChannelInterface getLogChannel() {
                return getJob() != null ? getJob().getLogChannel() : getJobMeta().getLogChannel();
            }
        };
    }

    public String getDatasourceId() {
        return datasourceId;
    }

    public void setDatasourceId(String datasourceId) {
        this.datasourceId = datasourceId;
    }
}
