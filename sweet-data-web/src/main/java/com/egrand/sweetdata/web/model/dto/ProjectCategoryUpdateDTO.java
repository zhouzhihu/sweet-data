package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "项目分类更新DTO")
public class ProjectCategoryUpdateDTO extends ProjectCategorySaveDTO {
}
