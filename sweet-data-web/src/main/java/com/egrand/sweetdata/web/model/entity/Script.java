package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.egrand.sweetdata.core.provider.execute.entity.SweetScript;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 脚本任务管理实体
 */
@Data
@TableName("egd_data_script")
public class Script extends SweetScript {

    /**
     * 模型更新脚本类型
     */
    public final static String MODEL_SCRIPT_TYPE_UPDATE = "update";

    /**
     * 模型校验脚本类型
     */
    public final static String MODEL_SCRIPT_TYPE_VALIDATE = "validate";

    /**
     * 指标脚本类型
     */
    public final static String MODEL_SCRIPT_TYPE_INDICATOR = "indicator";

    private Long id;
    private Long modelId;
    private String modelScriptType;
    private String categoryId;
    @TableField(exist = false)
    private String categoryName;
    private String scriptName;
    private String scriptDescription;
    private String scriptType;
    private String executeType;
    private String scriptId;
    private String scriptPath;
    private String scriptExtendedSetting;
    private Long scriptRepositoryId;
    private Long scriptQuartz;
    private String scriptQuartzCron;
    @TableField(exist = false)
    private String quartzDescription;
    private String syncStrategy;
    private String scriptLogLevel;
    private String scriptStatus;
    private String scriptParams;
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date addTime;
    private String addUser;
    private String addUserName;
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date editTime;
    private String editUser;
    private String editUserName;
    private int failRetryTime;
    private String failRetryScriptPath;
    private String failRetryParams;
    private String failRetryScriptId;
    private int failRetryType;
    private String failRetryScriptName;
    @TableField(exist = false)
    //虚拟字段，仅用于首页统计
    private Integer num;

    @Override
    public String getScriptRepositoryIdStr() {
        if (null == this.scriptRepositoryId)
            return null;
        return String.valueOf(this.scriptRepositoryId);
    }
}
