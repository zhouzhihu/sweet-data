package com.egrand.sweetdata.kettle.server.factory;

import com.egrand.sweetdata.core.config.SweetDataProperties;
import com.egrand.sweetdata.core.http.HttpModule;
import com.egrand.sweetdata.kettle.server.utils.KettleLogUtil;
import com.egrand.sweetdata.core.utils.CollectionUtil;
import com.egrand.sweetdata.core.utils.FileUtil;
import com.egrand.sweetdata.core.utils.SpringContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.pentaho.di.core.ProgressNullMonitorListener;
import org.pentaho.di.core.exception.KettleException;
import org.pentaho.di.core.logging.KettleLogStore;
import org.pentaho.di.core.logging.KettleLoggingEventListener;
import org.pentaho.di.core.logging.LogLevel;
import org.pentaho.di.job.Job;
import org.pentaho.di.job.JobMeta;
import org.pentaho.di.repository.AbstractRepository;
import org.pentaho.di.repository.Repository;
import org.pentaho.di.repository.RepositoryDirectoryInterface;

import java.util.HashMap;
import java.util.Map;

/**
 * kettle的kjb脚本执行器
 */
@Slf4j
public class JobExecute {

    /**
     * 运行单个kjb
     *
     * @param fullPathName kjb全路径名
     * @param params       kjb需要的命名参数
     * @param logLevel     日志级别
     */
    public static String run(String fullPathName, Map<String, String> params, LogLevel logLevel, String scriptId) throws KettleException {
        // 通过ktr全路径名获取ktr元数据
        JobMeta jm = new JobMeta(FileUtil.replaceSeparator(fullPathName), null);
        // 设置日志级别
        if (logLevel != null) {
            jm.setLogLevel(logLevel);
        }
        // 开始执行kjb
        return executeJob(null, jm, params, scriptId);
    }

    /**
     * 运行资源库中的kjb
     *
     * @param rep          资源库对象
     * @param jobPath      kjb所在路径
     * @param jobName      kjb名称
     * @param versionLabel 版本号，传入null表示执行最新的kjb
     * @param params       kjb需要的命名参数
     * @param logLevel     日志级别
     */
    public static String run(AbstractRepository rep, String jobPath, String jobName,
                             String versionLabel, Map<String, String> params, LogLevel logLevel, String scriptId) throws KettleException {
        // 根据相对目录地址获取ktr所在目录信息
        RepositoryDirectoryInterface rdi = rep.loadRepositoryDirectoryTree().findDirectory(FileUtil.getParentPath(jobPath));
        // 在指定资源库的目录下找到要执行的转换
        JobMeta jm = rep.loadJob(jobName, rdi, new ProgressNullMonitorListener(), versionLabel);
        // 设置日志级别
        if (logLevel != null) {
            jm.setLogLevel(logLevel);
        }
        // 开始执行kjb
        return executeJob(rep, jm, params, scriptId);
    }

    /**
     * kjb执行单元，所有的kjb执行都调用该方法
     *
     * @param rep    kjb所在资源库, 单个文件执行时传入null
     * @param jm     kjb元对象
     * @param params kjb需要的命名参数
     */
    private static String executeJob(Repository rep, JobMeta jm, Map<String, String> params, String scriptId) throws KettleException {

        // JobParam 需要加入到  JobMeta 中进行初始化
        if (CollectionUtil.isNotEmpty(params)) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                jm.setParameterValue(entry.getKey(), entry.getValue());
            }
        }

        // 通过元数据获取kjb的实例
        Job job = new Job(rep, jm);
        // 开启进程守护
        job.setDaemon(true);
        // 设置日志级别
        job.setLogLevel(jm.getLogLevel());
        // 开始执行kjb
        job.start();
        // 创建监听
        KettleLoggingEventListener kettleLoggingEventListener = logs -> {
            SweetDataProperties sweetDataProperties = SpringContextHolder.getBean(SweetDataProperties.class);
            HttpModule httpModule = SpringContextHolder.getBean(HttpModule.class);
            //日志实时输出到页面
            log.info("kettle实时执行日志：" + logs.getMessage().toString());
            //log.error(logs.getMessage().toString());
            Map<String, Object> values = new HashMap<>();
            Map<String, String> body = new HashMap<>();
            body.put("message", logs.getMessage().toString());
            values.put("body", body);
            httpModule.post(sweetDataProperties.getWebsocketUrl() + "/websocket/send?key=" + scriptId, values);
        };
        // 监听kettle日志
        KettleLogStore.getAppender().addLoggingEventListener(kettleLoggingEventListener);

        // 线程等待，直到kjb执行完成
        job.waitUntilFinished();
        // 执行完成后获取日志
        String logText = KettleLogUtil.getLogText(job.getLogChannelId(), true, job.getLogDate().getTime());
        // 判断执行过程中是否有错误
        if (job.getErrors() > 0) {
            throw new KettleException(logText);
        }
        //运行结束后，关闭监听
        KettleLogStore.getAppender().removeLoggingEventListener(kettleLoggingEventListener);
        return logText;
    }
}
