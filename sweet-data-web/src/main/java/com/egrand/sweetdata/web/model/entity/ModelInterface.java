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

    @TableField("request_method")
    private String requestMethod;

    @TableField("request_url")
    private String requestUrl;

    @TableField("request_params")
    private String requestParams;

    @TableField("request_headers")
    private String requestHeaders;

    @TableField("request_body")
    private String requestBody;
}
