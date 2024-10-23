package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "模型结构保存DTO")
public class ModelMetaDataUpdateDTO extends ModelMetaDataSaveDTO {

    @ApiModelProperty(value = "ID")
    private String id;
}
