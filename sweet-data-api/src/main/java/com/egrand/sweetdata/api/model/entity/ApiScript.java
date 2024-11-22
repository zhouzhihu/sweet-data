package com.egrand.sweetdata.api.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * API脚本管理
 */
@Data
@NoArgsConstructor
@TableName("egd_esb_api_script")
@ApiModel(value="ApiScript", description="")
public class ApiScript {

    @ApiModelProperty(value = "api id")
    @TableField("api_id")
    private Long apiId;

    @ApiModelProperty(value = "脚本")
    @TableField("script")
    private String script;

}
