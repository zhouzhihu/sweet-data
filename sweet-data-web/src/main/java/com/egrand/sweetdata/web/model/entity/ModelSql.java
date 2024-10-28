package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * SQL模型实体
 */
@TableName("egd_data_model_sql")
@Data
public class ModelSql {

    @TableField("model_id")
    private String modelId;

    @TableField("data_source_name")
    private String dataSourceName;

    @TableField("sql_statement")
    private String sqlStatement;

    @TableField("sql_args")
    private String sqlArgs;
}
