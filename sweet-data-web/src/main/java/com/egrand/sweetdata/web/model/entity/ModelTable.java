package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 数据库表模型实体
 */
@TableName("egd_data_model_table")
@Data
public class ModelTable {

    @TableField("model_id")
    private String modelId;

    @TableField("data_source_name")
    private String dataSourceName;

    @TableField("source_table_schema")
    private String sourceTableSchema;

    @TableField("source_table_name")
    private String sourceTableName;
}
