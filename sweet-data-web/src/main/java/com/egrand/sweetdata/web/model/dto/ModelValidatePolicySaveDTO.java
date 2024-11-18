package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(description = "模型校验策略DTO")
public class ModelValidatePolicySaveDTO {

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

    @ApiModelProperty(value = "是否分页(0:否;1:是)")
    private int splitPage;

    @ApiModelProperty(value = "分页记录数")
    private Integer pageLimit;

    @ApiModelProperty(value = "模型数据结构绑定规则保存列表")
    private List<ModelMetaDataRuleSaveDTO> modelMetaDataRuleSaveDTOList;
}
