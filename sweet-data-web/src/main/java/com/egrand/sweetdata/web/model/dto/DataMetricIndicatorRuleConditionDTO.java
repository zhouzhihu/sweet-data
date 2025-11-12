package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "指标模型指标库规则条件DTO")
public class DataMetricIndicatorRuleConditionDTO {

    @ApiModelProperty(value = "校验规则ID")
    private Long checkRuleId;

    @ApiModelProperty(value = "校验规则参数")
    private String checkRuleParam;

    @ApiModelProperty(value = "加扣分(0:加分;1:扣分)")
    private Integer scoreType;

    @ApiModelProperty(value = "分值")
    private float score;

    @ApiModelProperty(value = "加扣分原因")
    private String scoreReason;

    @ApiModelProperty(value = "问题描述")
    private String reasonDescribe;

    @ApiModelProperty(value = "处置指引")
    private String disposalGuide;
}
