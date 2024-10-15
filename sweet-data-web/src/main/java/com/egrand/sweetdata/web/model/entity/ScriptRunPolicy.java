package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 脚本运行策略实体
 */
@TableName("egd_data_script_run_policy")
@Data
public class ScriptRunPolicy {

    @TableField("id")
    private String id;

    @TableField("script_id")
    private String scriptId;

    @TableField("model_id")
    private String modelId;

    @TableField("run_policy")
    private String runPolicy;

    @TableField("script_quartz")
    private String scriptQuartz;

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
