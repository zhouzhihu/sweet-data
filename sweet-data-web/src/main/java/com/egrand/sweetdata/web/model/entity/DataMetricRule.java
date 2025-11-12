package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 指标模型规则库实体
 */
@TableName("egd_data_metric_rule")
@Data
public class DataMetricRule {

    @TableField("id")
    private Long id;

    @TableField("rule_name")
    private String ruleName;

    @TableField("rule_code")
    private String ruleCode;

    @TableField("rule_describe")
    private String ruleDescribe;

    @TableField("rule_category_id")
    private Long ruleCategoryId;

    @TableField("status")
    private Integer status;

    @TableField("database_code")
    private String databaseCode;

    @TableField("model_id")
    private Long modelId;

    @TableField("column_id")
    private Long columnId;

    @TableField("column_type")
    private String columnType;

    @TableField("column_dict")
    private String columnDict;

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
}
