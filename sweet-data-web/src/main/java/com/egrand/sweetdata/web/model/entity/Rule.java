package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 规则实体
 */
@TableName("egd_data_rule")
@Data
public class Rule {

    @TableField("id")
    private String id;

    @TableField("rule_category_id")
    private String ruleCategoryId;

    @TableField("rule_type")
    private String ruleType;

    @TableField("rule_name")
    private String ruleName;

    @TableField("rule_description")
    private String ruleDescription;

    @TableField("rule_class_path")
    private String ruleClassPath;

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
