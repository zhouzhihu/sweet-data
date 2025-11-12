package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.web.mapper.DataMetricIndicatorRuleConditionMapper;
import com.egrand.sweetdata.web.model.entity.DataMetricIndicatorRuleCondition;
import com.egrand.sweetdata.web.service.DataMetricIndicatorRuleConditionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;


/**
 * 指标规则条件Service实现
 */
@Service
@Slf4j
public class DataMetricIndicatorRuleConditionServiceImpl extends ServiceImpl<DataMetricIndicatorRuleConditionMapper, DataMetricIndicatorRuleCondition> implements DataMetricIndicatorRuleConditionService {

    @Override
    public Boolean deleteByIndicatorRuleId(Long indicatorRuleId) {
        LambdaQueryWrapper<DataMetricIndicatorRuleCondition> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DataMetricIndicatorRuleCondition::getIndicatorRuleId, indicatorRuleId);
        return super.remove(queryWrapper);
    }

    @Override
    public List<DataMetricIndicatorRuleCondition> listByIndicatorRuleId(Long indicatorRuleId) {
        LambdaQueryWrapper<DataMetricIndicatorRuleCondition> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DataMetricIndicatorRuleCondition::getIndicatorRuleId, indicatorRuleId);
        return super.list(queryWrapper);
    }
}
