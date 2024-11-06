package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "模型结构保存DTO")
public class ModelMetaDataSaveDTO {

    @ApiModelProperty(value = "列名")
    private String columnName;

    @ApiModelProperty(value = "列中文名")
    private String columnChineseName;

    @ApiModelProperty(value = "列类型")
    private String columnType;

    @ApiModelProperty(value = "列长度")
    private Integer columnLength;

    @ApiModelProperty(value = "列精度")
    private Integer columnPrecision;

    @ApiModelProperty(value = "列描述")
    private String columnDescription;

    @ApiModelProperty(value = "是否主键(0:否;1:是)")
    private Integer isPk;

    @ApiModelProperty(value = "不为空(0:否;1:是)")
    private Integer isNotNull;

    @ApiModelProperty(value = "是否自动递增(0:否;1:是)")
    private Integer useAutoinc;

    @ApiModelProperty(value = "排序")
    private Integer orderNo;
}
