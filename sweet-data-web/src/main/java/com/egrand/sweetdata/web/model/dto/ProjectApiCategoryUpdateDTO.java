package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "项目API分类更新DTO")
public class ProjectApiCategoryUpdateDTO {

    @ApiModelProperty(value = "API ID")
    private Long id;

    @ApiModelProperty(value = "父分类ID")
    private Long parentId;

    @ApiModelProperty(value = "分类名称")
    private String name;

    @ApiModelProperty(value = "路径")
    private String path;

}
