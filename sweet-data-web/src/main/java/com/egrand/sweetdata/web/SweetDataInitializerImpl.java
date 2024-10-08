package com.egrand.sweetdata.web;

import com.egrand.sweetdata.kettle.server.SweetInitializerImpl;
import com.egrand.sweetdata.kettle.server.properties.SweetKettleProperties;
import com.egrand.sweetdata.web.service.ScriptService;
import com.egrand.sweetdata.web.service.schedule.IScriptSchedulerFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * 系统初始化完成后执行操作
 */
@Slf4j
public class SweetDataInitializerImpl extends SweetInitializerImpl {

    private ApplicationContext applicationContext;

    @Autowired
    private IScriptSchedulerFactory scriptSchedulerFactory;

    @Autowired
    private ScriptService scriptService;

    @Autowired
    private SweetKettleProperties sweetKettleProperties;

    @Override
    public void initOther() {
        try {
            this.scriptSchedulerFactory.init(this.applicationContext);
            loadJar();
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 系统重启后，检查正在运行中的任务，添加至Quartz
        this.scriptService.initScriptJob();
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

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
