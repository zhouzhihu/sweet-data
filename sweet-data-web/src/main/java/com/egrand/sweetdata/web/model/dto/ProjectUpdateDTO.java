package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 项目VO
 */
@Data
@ApiModel(description = "项目更新DTO")
public class ProjectUpdateDTO extends ProjectSaveDTO {

    @ApiModelProperty(value = "id")
    private String id;
}
