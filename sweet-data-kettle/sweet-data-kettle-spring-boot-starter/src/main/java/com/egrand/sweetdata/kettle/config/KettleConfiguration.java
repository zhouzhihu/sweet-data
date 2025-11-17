package com.egrand.sweetdata.kettle.config;

import com.egrand.sweetdata.core.provider.Initializer;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
import com.egrand.sweetdata.core.provider.database.service.DataPreviewProviderService;
import com.egrand.sweetdata.core.provider.repository.service.RepositoryProviderService;
import com.egrand.sweetdata.core.provider.script.ScriptProviderService;
import com.egrand.sweetdata.kettle.server.KettleInitializerImpl;
import com.egrand.sweetdata.kettle.server.database.DataBaseProviderServiceImpl;
import com.egrand.sweetdata.kettle.server.database.DataPreviewProviderServiceImpl;
import com.egrand.sweetdata.kettle.server.service.executor.ExecuteFactory;
import com.egrand.sweetdata.core.provider.execute.IExecuteFactory;
import com.egrand.sweetdata.kettle.server.properties.SweetKettleExecutePoolProperties;
import com.egrand.sweetdata.kettle.server.properties.SweetKettleProperties;
import com.egrand.sweetdata.kettle.server.properties.SweetRepositoryPoolProperties;
import com.egrand.sweetdata.kettle.server.properties.SystemVariableProperties;
import com.egrand.sweetdata.kettle.server.repository.service.KettleRepositoryProviderServiceImpl;
import com.egrand.sweetdata.kettle.server.script.KettleScriptProviderServiceImpl;
import com.egrand.sweetdata.kettle.server.script.SyncScriptServiceFactory;
import com.egrand.sweetdata.kettle.server.script.generate.FileSyncScriptServiceImpl;
import com.egrand.sweetdata.kettle.server.script.generate.InterfacePageSyncScriptServiceImpl;
import com.egrand.sweetdata.kettle.server.script.generate.TableIncrementSyncScriptServiceImpl;
import com.egrand.sweetdata.kettle.server.script.generate.TableSyncScriptServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * kettle配置
 */
@Slf4j
@Configuration
@EnableConfigurationProperties({SweetKettleProperties.class, SweetRepositoryPoolProperties.class,
        SweetKettleExecutePoolProperties.class, SystemVariableProperties.class})
@Import({KettleExecutePoolConfiguration.class, SweetRepositoryPoolAutoConfiguration.class})
public class KettleConfiguration {

    /**
     * Kettle提供的资源库接口Service实现
     * @return
     */
    @Bean
    public RepositoryProviderService repositoryProviderService() {
        return new KettleRepositoryProviderServiceImpl();
    }

    /**
     * Kettle提供的脚本接口Service实现
     * @return
     */
    @Bean
    public ScriptProviderService scriptProviderService() {
        return new KettleScriptProviderServiceImpl();
    }

    /**
     * 执行工厂，kettle执行入口
     * @return
     */
    @Bean
    public IExecuteFactory executeFactory() {
        return new ExecuteFactory();
    }

    /**
     * 系统启动完成后初始化
     * @return
     */
    @Bean
    public Initializer kettleInitializerImpl() {
        return new KettleInitializerImpl();
    }

    /**
     * 数据库相关实现
     * @return
     */
    @Bean
    public DataBaseProviderService dataBaseService() {
        return new DataBaseProviderServiceImpl();
    }

    /**
     * 数据源预览实现
     * @return
     */
    @Bean
    public DataPreviewProviderService dataPreviewService() {
        return new DataPreviewProviderServiceImpl();
    }

    /**
     * 同步脚本工厂
     * @return
     */
    @Bean
    public SyncScriptServiceFactory syncScriptServiceFactory() {
        return new SyncScriptServiceFactory();
    }

    /**
     * SQL模型和Table模型支持，只支持同步增量的分页增量更新
     * @return
     */
    @Bean
    public TableIncrementSyncScriptServiceImpl tableIncrementSyncScriptService() {
        return new TableIncrementSyncScriptServiceImpl();
    }

    /**
     * SQL模型和Table模型支持，支持同步增量、同步修改和同步删除数据的全量不分页更新
     * @return
     */
    @Bean
    public TableSyncScriptServiceImpl tableSyncScriptService() {
        return new TableSyncScriptServiceImpl();
    }

    /**
     * 接口同步脚本服务
     * @return
     */
    @Bean
    public InterfacePageSyncScriptServiceImpl interfaceSyncScriptService() {
        return new InterfacePageSyncScriptServiceImpl();
    }

    /**
     * 文件同步脚本服务
     * @return
     */
    @Bean
    public FileSyncScriptServiceImpl fileSyncScriptService() {
        return new FileSyncScriptServiceImpl();
    }
}
