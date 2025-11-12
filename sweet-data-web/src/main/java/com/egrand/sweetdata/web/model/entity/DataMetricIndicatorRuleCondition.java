package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 指标模型指标库规则条件实体
 */
@TableName("egd_data_metric_indicator_rule_condition")
@Data
public class DataMetricIndicatorRuleCondition {

    @TableField("id")
    private Long id;

    @TableField("indicator_rule_id")
    private Long indicatorRuleId;

    @TableField("check_rule_id")
    private Long checkRuleId;

    @TableField("check_rule_param")
    private String checkRuleParam;

    @TableField("score_type")
    private Integer scoreType;

    @TableField("score")
    private float score;

    @TableField("score_reason")
    private String scoreReason;

    @TableField("reason_describe")
    private String reasonDescribe;

    @TableField("disposal_guide")
    private String disposalGuide;
}
