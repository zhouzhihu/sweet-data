package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 脚本任务执行步骤记录实体
 */
@Data
@TableName("egd_data_script_step_record")
public class ScriptStepRecord {

    @TableField("script_id")
    private String scriptId;

    @TableField("record_id")
    private String recordId;

    @TableField("step_name")
    private String stepName;

    @TableField("priority")
    private String priority;

    @TableField("lines_copy")
    private long linesCopy;

    @TableField("lines_read")
    private long linesRead;

    @TableField("lines_written")
    private long linesWritten;

    @TableField("lines_input")
    private long linesInput;

    @TableField("lines_output")
    private long linesOutput;

    @TableField("lines_updated")
    private long linesUpdated;

    @TableField("lines_rejected")
    private long linesRejected;

    @TableField("errors")
    private long errors;

    @TableField("step_execution_status")
    private String stepExecutionStatus;

    @TableField("status_description")
    private String statusDescription;

    @TableField("seconds")
    private double seconds;

    @TableField("speed")
    private String speed;
}
