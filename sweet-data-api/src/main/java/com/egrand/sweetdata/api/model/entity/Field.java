package com.egrand.sweetdata.api.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 资源管理
 */
@Data
@NoArgsConstructor
@TableName("egd_esb_field")
@ApiModel(value="字段", description="")
public class Field {

    @TableId(value = "id")
    @ApiModelProperty("主键")
    protected Long id;

    @ApiModelProperty(value = "父ID")
    @TableField("parent_id")
    private Long parentId;

    @ApiModelProperty(value = "字段名")
    @TableField("name")
    private String name;

    @ApiModelProperty(value = "字段值")
    @TableField("value")
    private String value;

    @ApiModelProperty(value = "字段类型")
    @TableField("type")
    private String type;

    @ApiModelProperty(value = "是否必填(0:非必填/1:必填)")
    @TableField("required")
    private int required;

    @ApiModelProperty(value = "默认值")
    @TableField("default_value")
    private String defaultValue;

    @ApiModelProperty(value = "验证类型(0:不验证;1:表达式验证;2:正则验证)")
    @TableField("validate_type")
    private String validateType;

    @ApiModelProperty(value = "验证表达式")
    @TableField("expression")
    private String expression;

    @ApiModelProperty(value = "验证说明")
    @TableField("error")
    private String error;

    @ApiModelProperty(value = "字段是否数组(0：否/1：是)")
    @TableField("is_array")
    private int isArray;

    @ApiModelProperty(value = "字段描述")
    @TableField("description")
    private String description;

    public boolean arrayField() {
        if (this.getIsArray() == 0)
            return false;
        return true;
    }
}
