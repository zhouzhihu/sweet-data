package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.web.model.dto.DataMetricIndicatorRuleDTO;
import com.egrand.sweetdata.web.model.entity.DataMetricIndicatorRule;

import java.util.List;

/**
 * 指标规则Service
 */
public interface DataMetricIndicatorRuleService extends IService<DataMetricIndicatorRule> {
    /**
     * 保存指标规则
     * @param indicatorId 指标ID
     * @param indicatorRuleList 指标规则列表
     * @return
     */
    Boolean save(Long indicatorId, List<DataMetricIndicatorRuleDTO> indicatorRuleList);

    /**
     * 根据指标ID删除参数
     * @param indicatorId 指标ID
     * @return 是否成功
     */
    Boolean deleteByIndicatorId(Long indicatorId);

    /**
     * 根据指标ID获取规则参数列表
     * @param indicatorId 指标ID
     * @return 参数列表
     */
    List<DataMetricIndicatorRuleDTO> listByIndicatorId(Long indicatorId);
}
