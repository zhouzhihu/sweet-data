package com.egrand.sweetdata.web.model.dto;

import cn.hutool.json.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(description = "模型更新DTO")
public class ModelUpdateDTO {

    @ApiModelProperty(value = "所属项目分类ID")
    private Long projectCategoryId;

    @ApiModelProperty(value = "数据源编码")
    private String databaseCode;

    @ApiModelProperty(value = "模型名称")
    private String modelName;

    @ApiModelProperty(value = "模型类型")
    private String modelType;

    @ApiModelProperty(value = "表模式")
    private String tableSchema;

    @ApiModelProperty(value = "表名")
    private String tableName;

    @ApiModelProperty(value = "表描述")
    private String tableDescription;

    @ApiModelProperty(value = "ETL SQL语句")
    private String columnEtlSql;

    @ApiModelProperty(value = "分页ETL语句")
    private String columnEtlPageSql;

    @ApiModelProperty(value = "表结构列表")
    private List<ModelMetaDataUpdateDTO> modelMetaDataUpdateDTOList;

    @ApiModelProperty(value = "扩展参数，用于存储不同模型类型的扩展参数")
    private JSONObject extendParams;
}
