package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 模型实体
 */
@TableName("egd_data_model")
@Data
public class Model {

    @TableField("id")
    private String id;

    @TableField("project_category_id")
    private String projectCategoryId;

    @TableField("database_code")
    private String databaseCode;

    @TableField("model_name")
    private String modelName;

    @TableField("model_type")
    private String modelType;

    @TableField("model_status")
    private Integer modelStatus;

    @TableField("table_schema")
    private String tableSchema;

    @TableField("table_name")
    private String tableName;

    @TableField("table_description")
    private String tableDescription;

    @TableField("column_etl_sql")
    private String columnEtlSql;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("add_time")
    private Date addTime;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("add_user")
    private String addUser;

    @TableField("edit_time")
    private Date editTime;

    @TableField("edit_user")
    private String editUser;

}
