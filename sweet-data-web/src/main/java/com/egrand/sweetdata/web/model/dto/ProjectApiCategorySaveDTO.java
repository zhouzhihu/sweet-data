package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "项目API分类保存DTO")
public class ProjectApiCategorySaveDTO {

    @ApiModelProperty(value = "所属项目ID")
    private String projectId;

    @ApiModelProperty(value = "父分类ID")
    private Long parentId;

    @ApiModelProperty(value = "分类名称")
    private String name;

    @ApiModelProperty(value = "路径")
    private String path;
}
