package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 模型API服务实体
 */
@TableName("egd_data_model_api")
@Data
public class ModelApi {

    @TableField("model_id")
    private String modelId;

    @TableField("model_columns")
    private String modelColumns;

    @TableField("model_filters")
    private String modelFilters;

    @TableField("api_id")
    private Long apiId;
}
