package com.egrand.sweetdata.web.model.entity;

import cn.hutool.json.JSONArray;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 模型结构实体
 */
@TableName("egd_data_model_metadata")
@Data
public class ModelMetaData {

    @TableField("id")
    private Long id;

    @TableField("model_id")
    private Long modelId;

    @TableField("column_name")
    private String columnName;

    @TableField("column_chinese_name")
    private String columnChineseName;

    @TableField("column_type")
    private String columnType;

    @TableField("column_format")
    private String columnFormat;

    @TableField("column_length")
    private Integer columnLength;

    @TableField("column_precision")
    private Integer columnPrecision;

    @TableField("column_description")
    private String columnDescription;

    @TableField("is_pk")
    private Integer isPk;

    @TableField("is_not_null")
    private Integer isNotNull;

    @TableField("use_autoinc")
    private Integer useAutoinc;

    @TableField("order_no")
    private Integer orderNo;

    @TableField(exist = false)
    private JSONArray rules = new JSONArray();
}
