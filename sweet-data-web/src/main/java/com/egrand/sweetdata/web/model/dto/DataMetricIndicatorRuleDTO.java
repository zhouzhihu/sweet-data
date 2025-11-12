package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(description = "指标模型指标库规则DTO")
public class DataMetricIndicatorRuleDTO {

    @ApiModelProperty(value = "规则ID")
    private Long ruleId;

    @ApiModelProperty(value = "规则条件集合")
    private List<DataMetricIndicatorRuleConditionDTO> indicatorRuleConditionList;
}
