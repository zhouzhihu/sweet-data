package com.egrand.sweetdata.web.model.dto;

import cn.hutool.json.JSONObject;
import com.egrand.sweetdata.api.model.dto.ApiSaveDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "模型API保存DTO")
public class ModelApiSaveDTO extends ApiSaveDTO {

    @ApiModelProperty(value = "模型ID")
    private String modelId;

    @ApiModelProperty(value = "模型展示列")
    private String modelColumns;

    @ApiModelProperty(value = "模型搜索条件")
    private JSONObject modelFilters;
}
