package com.egrand.sweetdata.core.provider.repository.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 资源库VO
 */
@Data
public class RepositoryVO {

    /**
     * ID
     */
    private String id;

    /**
     * 资源库名称
     */
    private String repName;

    /**
     * 资源库类型
     */
    private String repType;

    /**
     * 文件资源库路径
     */
    private String repBasePath;

    /**
     * 资源库数据库类型
     */
    private String dbType;

    /**
     * 资源库数据库访问模式
     */
    private String dbAccess;

    /**
     * 数据库主机名或者IP地址
     */
    private String dbHost;

    /**
     * 数据库端口号
     */
    private String dbPort;

    /**
     * 数据库名称
     */
    private String dbName;

    /**
     * 数据库登录账号
     */
    private String dbUsername;

    /**
     * 数据库登录密码
     */
    private String dbPassword;

    /**
     * 添加时间
     */
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date addTime;

    /**
     * 添加者
     */
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private String addUser;
}
