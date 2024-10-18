package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 项目VO
 */
@Data
@ApiModel(description = "项目保存DTO")
public class ProjectSaveDTO {

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "描述")
    private String description;
}
