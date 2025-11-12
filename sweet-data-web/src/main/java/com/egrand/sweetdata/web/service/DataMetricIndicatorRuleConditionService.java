package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.web.model.entity.DataMetricIndicatorRuleCondition;

import java.util.List;

/**
 * 指标规则条件Service
 */
public interface DataMetricIndicatorRuleConditionService extends IService<DataMetricIndicatorRuleCondition> {

    /**
     * 根据指标规则ID删除参数
     * @param indicatorRuleId 指标规则ID
     * @return 是否成功
     */
    Boolean deleteByIndicatorRuleId(Long indicatorRuleId);

    /**
     * 根据指标规则ID获取规则参数列表
     * @param indicatorRuleId 指标规则ID
     * @return 参数列表
     */
    List<DataMetricIndicatorRuleCondition> listByIndicatorRuleId(Long indicatorRuleId);
}
