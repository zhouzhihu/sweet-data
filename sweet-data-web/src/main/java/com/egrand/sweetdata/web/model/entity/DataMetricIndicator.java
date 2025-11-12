package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 指标模型指标库实体
 */
@TableName("egd_data_metric_indicator")
@Data
public class DataMetricIndicator {

    /**
     * 考核指标
     */
    public final static int KH_INDICATOR_TYPE = 0;

    /**
     * 监督指标
     */
    public final static int JD_INDICATOR_TYPE = 1;

    @TableField("id")
    private Long id;

    @TableField("project_id")
    private Long projectId;

    @TableField("indicator_name")
    private String indicatorName;

    @TableField("indicator_code")
    private String indicatorCode;

    @TableField("indicator_describe")
    private String indicatorDescribe;

    @TableField("indicator_category_id")
    private Long indicatorCategoryId;

    @TableField("indicator_type")
    private int indicatorType;

    @TableField("schedule_type")
    private String scheduleType;

    @TableField("schedule_conf")
    private String scheduleConf;

    @TableField("link_indicator_id")
    private Long linkIndicatorId;

    @TableField("link_indicator_name")
    private String linkIndicatorName;

    @TableField("link_indicator_type")
    private String linkIndicatorType;

    @TableField("link_parent_indicator_name")
    private String linkParentIndicatorName;

    @TableField("status")
    private Integer status;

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
