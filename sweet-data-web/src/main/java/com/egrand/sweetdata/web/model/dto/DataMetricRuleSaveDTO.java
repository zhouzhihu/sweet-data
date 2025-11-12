package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "指标模型规则库保存DTO")
public class DataMetricRuleSaveDTO {

    @ApiModelProperty(value = "规则名称")
    private String ruleName;

    @ApiModelProperty(value = "规则编码")
    private String ruleCode;

    @ApiModelProperty(value = "规则描述")
    private String ruleDescribe;

    @ApiModelProperty(value = "规则分类ID")
    private Long ruleCategoryId;

    @ApiModelProperty(value = "数据源编码")
    private String databaseCode;

    @ApiModelProperty(value = "数据模型ID")
    private Long modelId;

    @ApiModelProperty(value = "列ID")
    private Long columnId;

    @ApiModelProperty(value = "列类型")
    private String columnType;

    @ApiModelProperty(value = "列字典")
    private String columnDict;
}
