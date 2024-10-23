package com.egrand.sweetdata.web.model.entity;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 项目关联数据连接实体
 */
@TableName("egd_data_project_database")
@Data
public class ProjectDatabase {

    @TableField("project_id")
    private String projectId;

    @TableField("database_id")
    private String databaseId;
}
