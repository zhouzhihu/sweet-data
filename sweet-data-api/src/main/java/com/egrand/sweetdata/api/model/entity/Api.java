package com.egrand.sweetdata.api.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * API管理
 */
@Data
@NoArgsConstructor
@TableName("egd_esb_api")
@ApiModel(value="API", description="")
public class Api {

    /**
     * API类型
     */
    public static String TYPE_API = "api";

    /**
     * 文件夹类型
     */
    public static String TYPE_FOLDER = "folder";

    @TableId(value = "id")
    @ApiModelProperty("主键")
    protected Long id;

    @ApiModelProperty(value = "unid")
    @TableField("unid")
    private String unid;

    @ApiModelProperty(value = "父ID")
    @TableField("parent_id")
    private Long parentId;

    @ApiModelProperty(value = "类型(api:api;folder:文件夹)")
    @TableField("type")
    private String type;

    @ApiModelProperty(value = "租户编码")
    @TableField("tenant")
    private String tenant;

    @ApiModelProperty(value = "名称")
    @TableField("name")
    private String name;

    @ApiModelProperty(value = "请求方法")
    @TableField("method")
    private String method;

    @ApiModelProperty(value = "请求体")
    @TableField("request_body")
    private String requestBody;

    @ApiModelProperty(value = "输出结果")
    @TableField("response_body")
    private String responseBody;

    @ApiModelProperty(value = "路径")
    @TableField("path")
    protected String path;

    @ApiModelProperty(value = "接口描述")
    @TableField("description")
    private String description;

    @ApiModelProperty(value = "排序号")
    @TableField("order_no")
    private int orderNo;

}
