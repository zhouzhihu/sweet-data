package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 脚本任务执行记录实体
 */
@Data
@TableName("egd_data_script_record")
public class ScriptRecord {

    private String id;
    private String recordScriptId;
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date stopTime;
    private String recordStatus;
    private String logFilePath;
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date addTime;
    private String addUser;
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date editTime;
    private String editUser;
    @TableField(exist = false)
    private String scriptName;
    @TableField(exist = false)
    private String scriptDescription;
    @TableField(exist = false)
    private String categoryName;
    @TableField(exist = false)
    private List<ScriptStepRecord> scriptStepRecordList;


}
