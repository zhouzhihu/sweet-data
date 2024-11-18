package com.egrand.sweetdata.web.model.vo;

import com.egrand.sweetdata.web.model.dto.ModelValidatePolicySaveDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "模型校验策略VO")
public class ModelValidatePolicyVO extends ModelValidatePolicySaveDTO {

    @ApiModelProperty(value = "模型ID")
    private String modelId;
}
