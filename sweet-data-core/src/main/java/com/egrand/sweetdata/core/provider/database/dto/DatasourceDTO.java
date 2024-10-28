package com.egrand.sweetdata.core.provider.database.dto;

import lombok.Data;

import java.util.List;

/**
 * 数据源返回对象
 */
@Data
public class DatasourceDTO {

    /**
     * 数据源名称
     */
    private String dsName;

    /**
     * 数据源描述
     */
    private String describe;

    /**
     * 数据源类型
     */
    private String dsType;

    /**
     * 数据源地址
     */
    private String dsUrl;

    /**
     * 端口
     */
    private String port;

    /**
     * 数据源schema
     */
    private String database;

    /**
     * host
     */
    private String dbhost;

    /**
     * 数据源驱动类
     */
    private String driverClassName;

    /**
     * 数据源用户名
     */
    private String dsUsername;

    /**
     * 数据源密码
     */
    private String dsPassword;

    /**
     * 数据源id
     */
    private String datasourceId;

    /**
     * 数据源链接配置
     */
    private String dsConectorSetting;

    /**
     * 访问模式
     */
    private String access;

    private List<DatasourceParamsDTO> paramsDTOS;

}
