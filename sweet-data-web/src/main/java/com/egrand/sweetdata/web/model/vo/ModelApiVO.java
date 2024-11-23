package com.egrand.sweetdata.web.model.vo;

import com.egrand.sweetapi.core.model.ApiInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "模型API VO")
public class ModelApiVO extends ApiInfo {

    @ApiModelProperty(value = "模型ID")
    private String modelId;

    @ApiModelProperty(value = "模型展示列")
    private String modelColumns;

    @ApiModelProperty(value = "模型搜索条件")
    private String modelFilters;

    @ApiModelProperty(value = "API id")
    private Long apiId;
}
