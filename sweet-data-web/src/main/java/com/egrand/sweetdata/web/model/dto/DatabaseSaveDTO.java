package com.egrand.sweetdata.web.model.dto;

import com.egrand.sweetdata.core.provider.database.dto.AdvancedParametersDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "数据连接保存DTO")
public class DatabaseSaveDTO {

    @ApiModelProperty(value = "数据连接名称")
    private String name;

    @ApiModelProperty(value = "数据连接编码")
    private String code;

    @ApiModelProperty(value = "数据库类型编码")
    private String dbType;

    @ApiModelProperty(value = "数据库访问模式编码")
    private String dbAccess;

    @ApiModelProperty(value = "数据库主机名或者IP地址")
    private String hostName;

    @ApiModelProperty(value = "数据库名称")
    private String databaseName;

    @ApiModelProperty(value = "端口")
    private String port;

    @ApiModelProperty(value = "数据库登录账号")
    private String userName;

    @ApiModelProperty(value = "数据库登录密码")
    private String password;

    @ApiModelProperty(value = "数据表空间")
    private String dataTbs;

    @ApiModelProperty(value = "索引表空间")
    private String indexTbs;

    @ApiModelProperty(value = "自定义URL")
    private String customUrl;

    @ApiModelProperty(value = "自定义驱动")
    private String customDriverClass;

    @ApiModelProperty(value = "高级参数")
    private AdvancedParametersDTO dsConnectorSetting;
}
