package com.egrand.sweetdata.web.config;

import com.egrand.sweetdata.spring.boot.starter.SweetDataAutoConfiguration;
import com.egrand.sweetdata.core.config.SweetDataProperties;
import com.egrand.sweetdata.web.shiro.RepositoryAccessControlFilter;
import com.egrand.sweetdata.web.shiro.ShiroRealm;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.spring.LifecycleBeanPostProcessor;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.springframework.aop.framework.autoproxy.DefaultAdvisorAutoProxyCreator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;

import javax.servlet.Filter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shiro的安全管理器初始化
 */
@Slf4j
@Configuration
@AutoConfigureAfter(SweetDataAutoConfiguration.class)
public class ShiroConfiguration {

    @Autowired
    private SweetDataProperties sweetDataProperties;

    /**
     * 为了保证实现了Shiro内部lifecycle函数的bean执行,也是shiro的生命周期
     * 需要手动注册生命周期的后置管理器
     *
     * @return {@link LifecycleBeanPostProcessor}
     */
    @Bean(name = "lifecycleBeanPostProcessor")
    public static LifecycleBeanPostProcessor lifecycleBeanPostProcessor() {
        return new LifecycleBeanPostProcessor();
    }

    /**
     * 在引入spring aop的情况下。
     * 在@Controller注解的类的方法中加入@RequiresRole等shiro注解，会导致该方法无法映射请求，
     * 导致返回404。加入这项配置能解决这个bug，主要是解决 JDK 动态代理问题，需要指定成 CGLIB 代理方式
     */
    @Bean
    @DependsOn("lifecycleBeanPostProcessor")
    public DefaultAdvisorAutoProxyCreator defaultAdvisorAutoProxyCreator() {
        DefaultAdvisorAutoProxyCreator defaultAdvisorAutoProxyCreator = new DefaultAdvisorAutoProxyCreator();
        defaultAdvisorAutoProxyCreator.setProxyTargetClass(true);
        return defaultAdvisorAutoProxyCreator;
    }

    @Bean
    public ShiroFilterFactoryBean shiroFilterFactoryBean() {
        ShiroFilterFactoryBean shiroFilterFactoryBean = new ShiroFilterFactoryBean();
        shiroFilterFactoryBean.setSecurityManager(defaultWebSecurityManager());

        // 添加自定义过滤器
        Map<String, Filter> filters = new LinkedHashMap<>();
        filters.put("repositoryAccessControlFilter", new RepositoryAccessControlFilter());
        shiroFilterFactoryBean.setFilters(filters);

        // 配置ShiroFilter
        Map<String, String> filterChainDefinitionMap = new LinkedHashMap<>();
        filterChainDefinitionMap.put("/sweetData/repository/**", "repositoryAccessControlFilter[user:add]");
        // 可以匿名访问静态资源
        filterChainDefinitionMap.put("favicon.ico", "anon");
        filterChainDefinitionMap.put("/static/css/**", "anon");
        filterChainDefinitionMap.put("/static/fonts/**", "anon");
        filterChainDefinitionMap.put("/static/img/**", "anon");
        filterChainDefinitionMap.put("/img/**", "anon");
        filterChainDefinitionMap.put("/static/js/**", "anon");
        filterChainDefinitionMap.put("/static/lib/**", "anon");
        // 设置登录功能可以访问
        filterChainDefinitionMap.put("/login.html", "anon");
        filterChainDefinitionMap.put("/sweetData/login/in", "anon");
        // 设置swagger可以访问
        filterChainDefinitionMap.put("/swagger-ui.html", "anon");
        filterChainDefinitionMap.put("/doc.html", "anon");
        filterChainDefinitionMap.put("/webjars/**", "anon");
        filterChainDefinitionMap.put("/v2/**", "anon");
        filterChainDefinitionMap.put("/swagger-resources/**", "anon");
        // 设置服务API可以访问
        filterChainDefinitionMap.put("/api/**", "anon");
        filterChainDefinitionMap.put("/sweetData/model/**/runScriptResult", "anon");
        // 需要登录才能访问
        if (sweetDataProperties.isShouldLogin()) {
            // 设置需要管理员才能访问
            filterChainDefinitionMap.put("/sweetData/user/getUserByUsername", "authc");
            filterChainDefinitionMap.put("/sweetData/user/**", "authc,roles[admin]");
            filterChainDefinitionMap.put("/**", "authc");
            log.info("开启登录配置");
        } else {
            log.info("无需登录");
        }
        shiroFilterFactoryBean.setFilterChainDefinitionMap(filterChainDefinitionMap);
        shiroFilterFactoryBean.setLoginUrl("/login.html");
        shiroFilterFactoryBean.setSuccessUrl("/index.html");
        shiroFilterFactoryBean.setUnauthorizedUrl("/error.html");
        return shiroFilterFactoryBean;
    }

    /**
     * 手动注册自定义realm对象到spring中, 否则DefaultWebSecurityManager绑定Realm会失败
     *
     * @return {@link ShiroRealm}
     */
    @Bean
    public ShiroRealm shiroRealm() {
        return new ShiroRealm();
    }

    /**
     * 全局安全管理器配置
     * 绑定Realm数据对象
     * 绑定自定义session会话管理
     * 绑定自定义缓存实现
     *
     * @return {@link DefaultWebSecurityManager}
     */
    @Bean
    public DefaultWebSecurityManager defaultWebSecurityManager() {
        DefaultWebSecurityManager webSecurityManager = new DefaultWebSecurityManager();
        webSecurityManager.setRealm(shiroRealm());
        return webSecurityManager;
    }
}
