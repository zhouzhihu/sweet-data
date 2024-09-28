package com.egrand.sweetdata.web.shiro;

import org.apache.shiro.subject.Subject;
import org.apache.shiro.web.filter.AccessControlFilter;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

/**
 * 资源库访问权限Filter
 */
public class RepositoryAccessControlFilter extends AccessControlFilter {

    @Override
    protected boolean isAccessAllowed(ServletRequest request, ServletResponse response, Object mappedValue) throws Exception {
        Subject subject = getSubject(request, response);
        // 获取请求的资源标识符，如：/user/edit
        String path = getPathWithinApplication(request);
        // 调用服务层的方法来判断用户是否有权限访问该资源
        //boolean isPermitted = permissionService.isPermitted(subject.getPrincipal(), path);
        //return isPermitted || subject.isPermitted(mappedValue.toString());
        return true;
    }

    @Override
    protected boolean onAccessDenied(ServletRequest request, ServletResponse response) throws Exception {
        return false;
    }
}
