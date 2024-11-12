package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "规则分类更新DTO")
public class RuleCategoryUpdateDTO extends RuleCategorySaveDTO {
}
