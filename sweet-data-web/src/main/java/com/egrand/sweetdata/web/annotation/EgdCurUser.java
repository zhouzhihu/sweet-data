package com.egrand.sweetdata.web.annotation;

import java.lang.annotation.*;

/**
 * 请求的方法参数EgdUser上添加该注解，则注入当前登录人信息
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface EgdCurUser {
}
