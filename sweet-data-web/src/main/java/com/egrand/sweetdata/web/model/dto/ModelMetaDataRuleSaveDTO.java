package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(description = "模型数据结构绑定规则保存DTO")
public class ModelMetaDataRuleSaveDTO {

    @ApiModelProperty(value = "绑定规则ID")
    private String id;

    @ApiModelProperty(value = "列ID")
    private String columnId;

    @ApiModelProperty(value = "规则ID")
    private String ruleId;

    @ApiModelProperty(value = "错误编码")
    private String errorCode;

    @ApiModelProperty(value = "错误描述")
    private String errorDescription;

    @ApiModelProperty(value = "规则参数列表")
    private List<ModelMetaDataRuleParameterSaveDTO> modelMetaDataRuleParameterSaveDTOList;
}
