package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 脚本任务执行监控实体
 */
@Data
@TableName("egd_data_script_monitor")
public class ScriptMonitor {

    private Long id;
    private Long monitorScriptId;
    @TableField(exist = false)
    private String scriptName;
    @TableField(exist = false)
    private String categoryId;
    @TableField(exist = false)
    private String categoryName;
    @TableField(exist = false)
    private String scriptDescription;
    private Integer monitorSuccess;
    private Integer monitorFail;
    private String monitorStatus;
    private String runStatus;
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastSuccessTime;
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastExecuteTime;
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date nextExecuteTime;
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date addTime;
    private String addUser;
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date editTime;
    private String editUser;

}
