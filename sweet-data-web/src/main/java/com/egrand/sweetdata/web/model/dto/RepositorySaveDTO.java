package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "资源仓库保存DTO")
public class RepositorySaveDTO {

    @ApiModelProperty(value = "项目ID")
    private Long projectId;

    @ApiModelProperty(value = "资源库名称")
    private String repName;

    @ApiModelProperty(value = "资源库类型: fileRep-文件, dbRep-数据库")
    private String repType;

    @ApiModelProperty(value = "文件资源库路径: rep_type=fileRep生效")
    private String repBasePath;

    @ApiModelProperty(value = "资源库数据库类型（MYSQL、ORACLE）")
    private String dbType;

    @ApiModelProperty(value = "资源库数据库访问模式（Native, ODBC, OCI, Plugin, JNDI)")
    private String dbAccess;

    @ApiModelProperty(value = "资源库数据库主机名或者IP地址")
    private String dbHost;

    @ApiModelProperty(value = "资源库数据库端口号")
    private String dbPort;

    @ApiModelProperty(value = "资源库数据库名称")
    private String dbName;

    @ApiModelProperty(value = "数据库登录账号")
    private String dbUsername;

    @ApiModelProperty(value = "数据库登录密码")
    private String dbPassword;
}
