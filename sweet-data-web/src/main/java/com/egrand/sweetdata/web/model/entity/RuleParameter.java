package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 规则参数实体
 */
@TableName("egd_data_rule_parameter")
@Data
public class RuleParameter {

    @TableField("id")
    private String id;

    @TableField("rule_id")
    private String ruleId;

    @TableField("param_code")
    private String paramCode;

    @TableField("param_type")
    private String paramType;

    @TableField("param_required")
    private Integer paramRequired;

    @TableField("param_description")
    private Integer paramDescription;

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
