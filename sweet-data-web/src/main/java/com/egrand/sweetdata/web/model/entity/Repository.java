package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.egrand.sweetdata.core.provider.repository.entity.SweetRepository;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 资源库实体
 */
@Data
@TableName("egd_data_repository")
public class Repository extends SweetRepository {
    private static final long serialVersionUID = 1L;

    @TableField("id")
    private Long id;

    @TableField("project_id")
    private Long projectId;

    @TableField("rep_name")
    private String repName;

    @TableField("rep_type")
    private String repType;

    @TableField("rep_username")
    private String repUsername;

    @TableField("rep_password")
    private String repPassword;

    @TableField("rep_base_path")
    private String repBasePath;

    @TableField("db_type")
    private String dbType;

    @TableField("db_access")
    private String dbAccess;

    @TableField("db_host")
    private String dbHost;

    @TableField("db_port")
    private String dbPort;

    @TableField("db_name")
    private String dbName;

    @TableField("db_username")
    private String dbUsername;

    @TableField("db_password")
    private String dbPassword;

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

    @Override
    public String getIdStr() {
        if (null == this.id)
            return null;
        return String.valueOf(this.id);
    }
}
