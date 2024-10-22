package com.egrand.sweetdata.web.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;


@Data
@ApiModel(description = "资源库VO")
public class RepositoryVO {

    @ApiModelProperty(value = "ID")
    private String id;
    
    @ApiModelProperty(value = "资源库名称")
    private String repName;
    
    @ApiModelProperty(value = "资源库类型")
    private String repType;
    
    @ApiModelProperty(value = "文件资源库路径")
    private String repBasePath;
    
    @ApiModelProperty(value = "资源库数据库类型")
    private String dbType;
    
    @ApiModelProperty(value = "资源库数据库访问模式")
    private String dbAccess;
    
    @ApiModelProperty(value = "数据库主机名或者IP地址")
    private String dbHost;
    
    @ApiModelProperty(value = "数据库端口号")
    private String dbPort;
    
    @ApiModelProperty(value = "数据库名称")
    private String dbName;
    
    @ApiModelProperty(value = "数据库登录账号")
    private String dbUsername;

    @ApiModelProperty(value = "数据库登录密码")
    private String dbPassword;
    
    @ApiModelProperty(value = "添加时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date addTime;

    
    @ApiModelProperty(value = "添加者")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private String addUser;
}
