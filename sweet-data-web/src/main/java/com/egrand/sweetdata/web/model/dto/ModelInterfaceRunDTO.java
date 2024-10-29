package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "接口模型运行参数DTO")
public class ModelInterfaceRunDTO {

    @ApiModelProperty(value = "脚本")
    private String script;

    @ApiModelProperty(value = "运行参数")
    private String runArgs;
}
