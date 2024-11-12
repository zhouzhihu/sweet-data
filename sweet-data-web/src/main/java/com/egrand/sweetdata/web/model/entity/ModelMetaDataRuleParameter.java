package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 模型数据结构绑定规则参数实体
 */
@TableName("egd_data_model_metadata_rule_parameter")
@Data
public class ModelMetaDataRuleParameter {

    @TableField("id")
    private String id;

    @TableField("metadata_rule_id")
    private String metadataRuleId;

    @TableField("param_id")
    private String paramId;

    @TableField("param_value")
    private String paramValue;
}
