package com.egrand.sweetdata.kettle.config;

import com.egrand.sweetdata.kettle.server.properties.SweetKettleExecutePoolProperties;
import com.egrand.sweetdata.kettle.server.properties.SystemVariableProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * kettle异步线程池配置
 */
@Slf4j
@Configuration
@EnableConfigurationProperties({SweetKettleExecutePoolProperties.class, SystemVariableProperties.class})
public class KettleExecutePoolConfiguration {

    @Autowired
    private SweetKettleExecutePoolProperties sweetKettleExecutePoolProperties;

    @Bean("asyncTaskExecutor")
    public Executor myTaskAsyncPool() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(sweetKettleExecutePoolProperties.getCorePoolSize());
        executor.setMaxPoolSize(sweetKettleExecutePoolProperties.getMaxPoolSize());
        executor.setQueueCapacity(sweetKettleExecutePoolProperties.getQueueCapacity());
        executor.setKeepAliveSeconds(sweetKettleExecutePoolProperties.getKeepAliveSeconds());

        //线程池名的前缀：设置好了之后可以方便我们定位处理任务所在的线程池
        executor.setThreadNamePrefix("dp-async-");
        // 当pool已经达到max size的时候，如何处理新任务
        // 这里采用了CallerRunsPolicy策略，当线程池没有处理能力的时候，
        // 该策略会直接在 execute 方法的调用线程中运行被拒绝的任务；
        // 如果线程池已关闭，则会丢弃该任务
        executor.setRejectedExecutionHandler(new RejectedExecutionHandler() {

            @Override
            public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
                log.error("异步线程池已经满了，本次操作同步执行。");
                if (!executor.isShutdown()) {
                    r.run();
                }
            }
        });

        executor.initialize();
        return executor;
    }

}
