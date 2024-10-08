package com.egrand.sweetdata.kettle.server;

import com.egrand.sweetdata.kettle.server.repository.pool.RepositoryObjectPool;
import com.egrand.sweetdata.kettle.server.repository.service.SweetRepositoryService;
import com.egrand.sweetdata.core.utils.FileUtil;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.kettle.server.properties.SweetKettleProperties;
import com.egrand.sweetdata.kettle.server.properties.SweetRepositoryPoolProperties;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.pentaho.di.core.KettleEnvironment;
import org.pentaho.di.core.exception.KettleException;
import org.pentaho.di.core.plugins.PluginFolder;
import org.pentaho.di.core.plugins.StepPluginType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;

import java.util.List;

@Slf4j
public abstract class SweetInitializerImpl implements ApplicationListener<ApplicationEvent>, ApplicationContextAware {

    @Autowired
    private RepositoryObjectPool repositoryObjectPool;

    @Autowired
    private SweetRepositoryPoolProperties sweetRepositoryPoolProperties;

    @Autowired
    private SweetKettleProperties sweetKettleProperties;

    @Autowired
    private SweetRepositoryService sweetRepositoryService;

    @SneakyThrows
    @Override
    public void onApplicationEvent(ApplicationEvent applicationEvent) {
        if (applicationEvent instanceof ApplicationReadyEvent) {
            environmentInit();
            initRepository();
            initOther();
        }
    }

    private void environmentInit() throws KettleException {
        // 自定义环境初始化
        localEnvironmentInit();
        // kettle环境初始化
        KettleEnvironment.init();
    }

    /**
     * 其它初始化
     */
    public void initOther(){

    }

    /**
     * Kettle本地环境初始化
     */
    private void localEnvironmentInit() {
        log.info("KETTLE HOME:" + sweetKettleProperties.kettleHome);
        System.getProperties().put("KETTLE_HOME", sweetKettleProperties.kettleHome);
        if (StringUtil.hasText(sweetKettleProperties.kettlePluginPackages)) {
            log.info("KETTLE_PLUGIN_PACKAGES:" + sweetKettleProperties.kettlePluginPackages);
            System.getProperties().put("KETTLE_PLUGIN_PACKAGES", FileUtil.replaceSeparator(sweetKettleProperties.kettlePluginPackages));
            System.setProperty("KETTLE_PLUGIN_BASE_FOLDERS",  FileUtil.replaceSeparator(sweetKettleProperties.kettlePluginPackages));
            // 加载Kettle插件
            StepPluginType.getInstance().getPluginFolders().add(new PluginFolder(sweetKettleProperties.kettlePluginPackages, false, true));
        }
    }

    /**
     * Kettle资源库初始化
     */
    private void initRepository() {
        if (sweetRepositoryPoolProperties.getInitialSize() <= 0) {
            return;
        }

        int size = Math.min(sweetRepositoryPoolProperties.getInitialSize(), sweetRepositoryPoolProperties.getMaxIdle());
        for (int i = 0; i < size; i++) {
            try {
                List<String> ids = sweetRepositoryService.listIds();
                for (String id : ids) {
                    repositoryObjectPool.addObject(id);
                }
            } catch (Exception e) {
                log.error("初始化资源库对象池异常，异常信息为:{}", e.getMessage());
            }
        }
    }
}
