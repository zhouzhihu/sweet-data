package com.egrand.sweetdata.web.config;

import com.egrand.sweetdata.spring.boot.starter.SweetDataAutoConfiguration;
import com.egrand.sweetdata.core.config.SweetDataProperties;
import com.egrand.sweetdata.web.annotation.TokenArgumentResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * WebMVC配置
 */
@Configuration
@AutoConfigureAfter(SweetDataAutoConfiguration.class)
public class WebMvcConfiguration implements WebMvcConfigurer {

    @Autowired
    private SweetDataProperties sweetDataProperties;

    static final String ORIGINS[] = new String[] { "GET", "POST", "PUT", "DELETE", "HEAD" };

    /**
     * 资源处理器
     *
     * @param registry
     */
//    @Override
//    public void addResourceHandlers(ResourceHandlerRegistry registry) {
//        registry.addResourceHandler("/static/**").addResourceLocations("classpath:/static/");
//        registry.addResourceHandler("swagger-ui.html", "doc.html")
//                .addResourceLocations("classpath:/META-INF/resources/");
//        registry.addResourceHandler("/webjars/**")
//                .addResourceLocations("classpath:/META-INF/resources/webjars/");
//    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowCredentials(true)
                .allowedMethods(ORIGINS)
                .maxAge(3600)
                .allowedHeaders("Accept", "Origin", "X-Requested-With", "Content-Type", "X-Auth-Token");
    }

    /**
     * 默认首页
     *
     * @param registry 视图注册器
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        if (sweetDataProperties.isShouldLogin()) {
            registry.addViewController("/").setViewName("login.html");
            registry.setOrder(Ordered.HIGHEST_PRECEDENCE);
        }
    }

    @Bean
    public TokenArgumentResolver tokenArgumentResolver() {
        return new TokenArgumentResolver();
    }

    /**
     * Token参数解析
     *
     * @param argumentResolvers 解析类
     */
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
        //注入用户信息
        argumentResolvers.add(tokenArgumentResolver());
    }
}
