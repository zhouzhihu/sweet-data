package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "规则参数保存DTO")
public class RuleParameterUpdateDTO extends RuleParameterSaveDTO {

    @ApiModelProperty(value = "主键")
    private String id;
}
