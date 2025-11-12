package com.egrand.sweetdata.web.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 指标模型指标库规则实体
 */
@TableName("egd_data_metric_indicator_rule")
@Data
public class DataMetricIndicatorRule {

    @TableField("id")
    private Long id;

    @TableField("indicator_id")
    private Long indicatorId;

    @TableField("rule_id")
    private Long ruleId;
}
