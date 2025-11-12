package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "指标策略DTO")
public class DataMetricIndicatorPolicySaveDTO {

    @ApiModelProperty(value = "执行策略")
    private String runPolicy;

    @ApiModelProperty(value = "定时策略表达式")
    private String scriptQuartzCron;

    @ApiModelProperty(value = "执行日志级别")
    private String runLogLevel;

    @ApiModelProperty(value = "是否分页(0:否;1:是)")
    private int splitPage;

    @ApiModelProperty(value = "分页记录数")
    private Integer pageLimit;
}
