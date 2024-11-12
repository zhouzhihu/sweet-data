package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 模型数据结构绑定规则实体
 */
@TableName("egd_data_model_metadata_rule")
@Data
public class ModelMetaDataRule {

    @TableField("id")
    private String id;

    @TableField("model_id")
    private String modelId;

    @TableField("column_id")
    private String columnId;

    @TableField("rule_type")
    private String ruleType;

    @TableField("rule_id")
    private Integer ruleId;
}
