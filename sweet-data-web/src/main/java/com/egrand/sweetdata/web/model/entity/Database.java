package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.egrand.sweetdata.core.provider.database.DataSourceWrap;
import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 数据库连接实体
 */
@TableName("egd_data_database")
@Data
public class Database {

    @TableField("id")
    private Long id;

    @TableField("name")
    private String name;

    @TableField("code")
    private String code;

    @TableField("db_type")
    private String dbType;

    @TableField("db_access")
    private String dbAccess;

    @TableField("host_name")
    private String hostName;

    @TableField("database_name")
    private String databaseName;

    @TableField("port")
    private String port;

    @TableField("user_name")
    private String userName;

    @TableField("password")
    private String password;

    @TableField("server_name")
    private String serverName;

    @TableField("url")
    private String url;

    @TableField("driver_class_name")
    private String driverClassName;

    @TableField("data_tbs")
    private String dataTbs;

    @TableField("index_tbs")
    private String indexTbs;

    @TableField("connector_setting")
    private String connectorSetting;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("add_time")
    private Date addTime;

    @TableField("add_user")
    private String addUser;

    @TableField("add_user_name")
    private String addUserName;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("edit_time")
    private Date editTime;

    @TableField("edit_user")
    private String editUser;

    @TableField("edit_user_name")
    private String editUserName;

    public DataSourceWrap toDataSourceWrap() {
        DataSourceWrap dataSourceWrap = new DataSourceWrap();
        dataSourceWrap.setDatabaseType(this.getDbType());
        dataSourceWrap.setHost(this.getHostName());
        dataSourceWrap.setPort(this.getPort());
        dataSourceWrap.setDb(this.getDatabaseName());
        dataSourceWrap.setUser(this.getUserName());
        dataSourceWrap.setPass(this.getPassword());
        return dataSourceWrap;
    }

    public DatasourceDTO toDatasourceDTO() {
        DatasourceDTO datasourceDTO = new DatasourceDTO();
        datasourceDTO.setDsName(this.getName());
        datasourceDTO.setDescribe(this.getName());
        datasourceDTO.setDsType(this.getDbType());
        datasourceDTO.setDsUrl(this.getUrl());
        datasourceDTO.setPort(this.getPort());
        datasourceDTO.setDatabase(this.getDatabaseName());
        datasourceDTO.setDbhost(this.getHostName());
        datasourceDTO.setDriverClassName(this.getDriverClassName());
        datasourceDTO.setDsUsername(this.getUserName());
        datasourceDTO.setDsPassword(this.getPassword());
        datasourceDTO.setDatasourceId(this.getCode());
        datasourceDTO.setAccess(this.getDbAccess());
        datasourceDTO.setDsConectorSetting(this.getConnectorSetting());
        return datasourceDTO;
    }
}
