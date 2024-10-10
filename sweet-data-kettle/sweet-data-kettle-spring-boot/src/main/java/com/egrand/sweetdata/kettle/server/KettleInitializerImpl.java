package com.egrand.sweetdata.kettle.server;

import com.egrand.sweetdata.core.provider.Initializer;
import com.egrand.sweetdata.core.utils.FileUtil;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.kettle.server.properties.SweetKettleProperties;
import com.egrand.sweetdata.kettle.server.properties.SweetRepositoryPoolProperties;
import com.egrand.sweetdata.kettle.server.repository.pool.RepositoryObjectPool;
import com.egrand.sweetdata.kettle.server.repository.service.SweetRepositoryService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.pentaho.di.core.KettleEnvironment;
import org.pentaho.di.core.exception.KettleException;
import org.pentaho.di.core.plugins.PluginFolder;
import org.pentaho.di.core.plugins.StepPluginType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.List;

@Slf4j
public class KettleInitializerImpl implements Initializer {

    @Autowired
    private RepositoryObjectPool repositoryObjectPool;

    @Autowired
    private SweetRepositoryPoolProperties sweetRepositoryPoolProperties;

    @Autowired
    private SweetKettleProperties sweetKettleProperties;

    @Autowired
    private SweetRepositoryService sweetRepositoryService;

    @Override
    public void init(ApplicationContext applicationContext) {
        log.info("开始加载kettle环境....");
        try {
            environmentInit();
        } catch (KettleException e) {
            e.printStackTrace();
        }
        initRepository();
        loadJar();
        log.info("加载kettle环境完成！");
    }

    private void environmentInit() throws KettleException {
        // 自定义环境初始化
        localEnvironmentInit();
        // kettle环境初始化
        KettleEnvironment.init();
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

    /**
     * 加载外部驱动jar包
     */
    public void loadJar() {
        File folder = new File(sweetKettleProperties.getDrivesDir());
        if (!folder.exists()) {
            log.warn("驱动文件夹不存在，正在创建");
            folder.mkdirs();
            return;
        }
        File[] listOfFiles = folder.listFiles();
        for (File file : listOfFiles) {
            String fileExt = file.getName().substring(file.getName().lastIndexOf(".") + 1, file.getName().length());
            if ("jar".equalsIgnoreCase(fileExt) || "war".equalsIgnoreCase(fileExt)) {
                log.info("加载外部驱动类：" + file.getName());
                // 从URLClassLoader类中获取类所在文件夹的方法，jar也可以认为是一个文件夹
                Method method = null;
                try {
                    method = URLClassLoader.class.getDeclaredMethod("addURL", URL.class);
                } catch (NoSuchMethodException | SecurityException e1) {
                    e1.printStackTrace();
                }
                //获取方法的访问权限以便写回
                boolean accessible = method.isAccessible();
                try {
                    method.setAccessible(true);
                    // 获取系统类加载器
                    URLClassLoader classLoader = (URLClassLoader) ClassLoader.getSystemClassLoader();
                    URL url = file.toURI().toURL();
                    method.invoke(classLoader, url);
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    method.setAccessible(accessible);
                }
            }
        }

    }
}
