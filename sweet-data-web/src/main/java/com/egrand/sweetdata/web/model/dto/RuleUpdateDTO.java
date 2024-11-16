package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(description = "规则更新DTO")
public class RuleUpdateDTO {

    @ApiModelProperty(value = "规则分类ID")
    private String ruleCategoryId;

    @ApiModelProperty(value = "规则类型(trans:清洗转换;check:校验)")
    private String ruleType;

    @ApiModelProperty(value = "规则名称")
    private String ruleName;

    @ApiModelProperty(value = "规则描述")
    private String ruleDescription;

    @ApiModelProperty(value = "规则类路径")
    private String ruleClassPath;

    @ApiModelProperty(value = "规则参数列表")
    private List<RuleParameterUpdateDTO> ruleParameterUpdateDTOList;
}
