package com.egrand.sweetdata.web.model.vo;

import com.egrand.sweetdata.web.model.dto.RuleUpdateDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "规则展示VO")
public class RuleVO extends RuleUpdateDTO {

    @ApiModelProperty(value = "规则ID")
    private String ruleId;

}
