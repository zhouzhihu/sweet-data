package com.egrand.sweetdata.web.model.vo;

import com.egrand.sweetdata.web.model.dto.DatabaseSaveDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "项目关联数据连接信息")
public class ProjectDatabaseVO extends DatabaseSaveDTO {

    @ApiModelProperty(value = "数据连接ID")
    private String id;

    @ApiModelProperty(value = "项目ID")
    private String projectId;

    @ApiModelProperty(value = "项目名称")
    private String projectName;
}
