package com.egrand.sweetdata.api.model.dto;

import com.egrand.sweetapi.core.model.BaseDefinition;
import com.egrand.sweetapi.core.model.Header;
import com.egrand.sweetapi.core.model.Parameter;
import com.egrand.sweetapi.core.model.Path;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.Accessors;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = false)
@Builder
@ApiModel(value = "ApiSaveDTO", description = "API保存DTO")
public class ApiSaveDTO implements Serializable {

    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "父ID")
    private Long parentId;

    @ApiModelProperty(value = "类型(api:api;folder:文件夹)")
    @NotEmpty(message = "类型不能为空")
    private String type;

    @ApiModelProperty(value = "名称")
    @NotEmpty(message = "类型不能为空")
    @Length(max = 255, message = "账号长度不能超过255")
    private String name;

    @ApiModelProperty(value = "请求方法")
    private String method;

    @ApiModelProperty(value = "路径")
    @Length(max = 255, message = "路径长度不能超过255")
    protected String path;

    @ApiModelProperty(value = "请求体")
    private String requestBody;

    @ApiModelProperty(value = "输出结果")
    private String responseBody;

    @ApiModelProperty(value = "脚本")
    protected String script;

    @ApiModelProperty(value = "接口描述")
    private String description;

    @ApiModelProperty(value = "设置的请求参数")
    private List<Parameter> parameters;

    @ApiModelProperty(value = "请求头")
    private List<Header> headers;

    @ApiModelProperty(value = "路径变量")
    private List<Path> paths;

    @ApiModelProperty(value = "请求体属性")
    private BaseDefinition requestBodyDefinition;

    @ApiModelProperty(value = "输出结果属性")
    private List<BaseDefinition> responseBodyDefinition;

    @ApiModelProperty(value = "添加时间")
    private Date addTime;

    @ApiModelProperty(value = "添加者")
    private String addUser;

    @ApiModelProperty(value = "添加者昵称")
    private String addUserName;

    @ApiModelProperty(value = "编辑时间")
    private Date editTime;

    @ApiModelProperty(value = "编辑者")
    private String editUser;

    @ApiModelProperty(value = "编辑者昵称")
    private String editUserName;
}
