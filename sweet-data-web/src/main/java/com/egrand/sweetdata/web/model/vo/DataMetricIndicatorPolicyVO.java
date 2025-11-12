package com.egrand.sweetdata.web.model.vo;

import com.egrand.sweetdata.web.model.dto.DataMetricIndicatorPolicySaveDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "指标策略VO")
public class DataMetricIndicatorPolicyVO extends DataMetricIndicatorPolicySaveDTO {

    @ApiModelProperty(value = "指标ID")
    private Long indicatorId;
}
