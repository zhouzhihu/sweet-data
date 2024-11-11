package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "模型更新策略DTO")
public class ModelUpdatePolicyUpdateDTO {

    @ApiModelProperty(value = "资源库ID")
    private String repositoryId;

    @ApiModelProperty(value = "资源库目录ID")
    private String dirId;

    @ApiModelProperty(value = "执行策略")
    private String runPolicy;

    @ApiModelProperty(value = "定时策略")
    private String scriptQuartz;

    @ApiModelProperty(value = "执行日志级别")
    private String runLogLevel;

    @ApiModelProperty(value = "更新方式")
    private String updateMethod;

    @ApiModelProperty(value = "更新范围")
    private String updateRange;

    @ApiModelProperty(value = "增量识别方式")
    private String incrementMethod;

    @ApiModelProperty(value = "对比字段")
    private String compareField;

    @ApiModelProperty(value = "是否分页(0:否;1:是)")
    private int splitPage;

    @ApiModelProperty(value = "分页记录数")
    private Integer pageLimit;
}
