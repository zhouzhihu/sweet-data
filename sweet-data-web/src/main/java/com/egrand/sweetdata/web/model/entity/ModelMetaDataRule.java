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

    /**
     * 清洗转换规则类型
     */
    public final static String RULE_TYPE_TRANS = "trans";

    /**
     * 校验规则类型
     */
    public final static String RULE_TYPE_CHECK = "check";

    @TableField("id")
    private String id;

    @TableField("model_id")
    private String modelId;

    @TableField("column_id")
    private String columnId;

    @TableField("rule_type")
    private String ruleType;

    @TableField("rule_id")
    private String ruleId;

    @TableField("error_code")
    private String errorCode;

    @TableField("error_description")
    private String errorDescription;
}
