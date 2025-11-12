package com.egrand.sweetdata.web.model.vo;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel(description = "指标模型指标库VO")
public class DataMetricIndicatorVO {

    @ApiModelProperty(value = "ID")
    private String id;

    @ApiModelProperty(value = "项目ID")
    private Long projectId;

    @ApiModelProperty(value = "指标名称")
    private String indicatorName;

    @ApiModelProperty(value = "指标编码")
    private String indicatorCode;

    @ApiModelProperty(value = "指标分类")
    private String indicatorCategoryName;

    @ApiModelProperty(value = "指标描述")
    private String indicatorDescribe;

    @ApiModelProperty(value = "执行频率")
    private String scheduleType;

    @ApiModelProperty(value = "执行时间")
    private String scheduleConf;

    @ApiModelProperty(value = "关联考核指标名称")
    private String linkIndicatorName;

    @ApiModelProperty(value = "关联考核指标考核方式")
    private String linkIndicatorType;

    @ApiModelProperty(value = "上级考核指标名称")
    private String linkParentIndicatorName;

    @ApiModelProperty(value = "添加时间")
    private Date addTime;

    @ApiModelProperty(value = "添加者")
    private String addUser;
}
