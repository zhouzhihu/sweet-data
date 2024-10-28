package com.egrand.sweetdata.web.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.List;

@Data
@ApiModel(description = "表和视图")
public class TableAndViewVO {

    @ApiModelProperty(value = "表列表")
    private List<String> tables;

    @ApiModelProperty(value = "视图列表")
    private List<String> views;

}
