package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "规则参数保存DTO")
public class RuleParameterSaveDTO {

    @ApiModelProperty(value = "参数编码")
    private String paramCode;

    @ApiModelProperty(value = "参数类型(可选项值：string,json,file,int,long,boolean,date,datetime,float,double)")
    private String paramType;

    @ApiModelProperty(value = "必填(0:否;1:是)")
    private Integer paramRequired;

    @ApiModelProperty(value = "参数说明")
    private String paramDescription;
}
