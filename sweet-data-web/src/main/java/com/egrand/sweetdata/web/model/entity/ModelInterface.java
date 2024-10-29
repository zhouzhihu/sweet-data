package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 接口模型实体
 */
@TableName("egd_data_model_interface")
@Data
public class ModelInterface {

    @TableField("model_id")
    private String modelId;

    @TableField("script")
    private String script;

    @TableField("run_args")
    private String runArgs;
}
