package com.egrand.sweetdata.web.model.vo;

import com.egrand.sweetdata.web.model.dto.ModelUpdateDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "模型展示DTO")
public class ModelVO extends ModelUpdateDTO {

    @ApiModelProperty(value = "模型ID")
    private String modelId;
}
