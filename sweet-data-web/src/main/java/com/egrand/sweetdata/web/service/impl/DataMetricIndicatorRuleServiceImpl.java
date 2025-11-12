package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.web.mapper.DataMetricIndicatorRuleMapper;
import com.egrand.sweetdata.web.model.dto.DataMetricIndicatorRuleConditionDTO;
import com.egrand.sweetdata.web.model.dto.DataMetricIndicatorRuleDTO;
import com.egrand.sweetdata.web.model.entity.DataMetricIndicatorRule;
import com.egrand.sweetdata.web.model.entity.DataMetricIndicatorRuleCondition;
import com.egrand.sweetdata.web.service.DataMetricIndicatorRuleConditionService;
import com.egrand.sweetdata.web.service.DataMetricIndicatorRuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


/**
 * 指标规则Service实现
 */
@Service
@Slf4j
public class DataMetricIndicatorRuleServiceImpl extends ServiceImpl<DataMetricIndicatorRuleMapper, DataMetricIndicatorRule> implements DataMetricIndicatorRuleService {

    @Autowired
    private DataMetricIndicatorRuleConditionService dataMetricIndicatorRuleConditionService;

    @Override
    public Boolean save(Long indicatorId, List<DataMetricIndicatorRuleDTO> indicatorRuleList) {
        if (null != indicatorRuleList && indicatorRuleList.size() > 0) {
            indicatorRuleList.forEach(rule -> {
                DataMetricIndicatorRule dataMetricIndicatorRule = new DataMetricIndicatorRule();
                dataMetricIndicatorRule.setIndicatorId(indicatorId);
                dataMetricIndicatorRule.setRuleId(rule.getRuleId());
                super.save(dataMetricIndicatorRule);
                List<DataMetricIndicatorRuleConditionDTO> indicatorRuleConditionList = rule.getIndicatorRuleConditionList();
                indicatorRuleConditionList.forEach(condition -> {
                    DataMetricIndicatorRuleCondition dataMetricIndicatorRuleCondition = new DataMetricIndicatorRuleCondition();
                    dataMetricIndicatorRuleCondition.setIndicatorRuleId(dataMetricIndicatorRule.getId());
                    dataMetricIndicatorRuleCondition.setCheckRuleId(condition.getCheckRuleId());
                    dataMetricIndicatorRuleCondition.setCheckRuleParam(condition.getCheckRuleParam());
                    dataMetricIndicatorRuleCondition.setScoreType(condition.getScoreType());
                    dataMetricIndicatorRuleCondition.setScore(condition.getScore());
                    dataMetricIndicatorRuleCondition.setScoreReason(condition.getScoreReason());
                    dataMetricIndicatorRuleCondition.setReasonDescribe(condition.getReasonDescribe());
                    dataMetricIndicatorRuleCondition.setDisposalGuide(condition.getDisposalGuide());
                    this.dataMetricIndicatorRuleConditionService.save(dataMetricIndicatorRuleCondition);
                });
            });
        }
        return true;
    }

    @Override
    public Boolean deleteByIndicatorId(Long indicatorId) {
        LambdaQueryWrapper<DataMetricIndicatorRule> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DataMetricIndicatorRule::getIndicatorId, indicatorId);
        // 根据指标规则删除指标规则条件
        List<DataMetricIndicatorRule> dataMetricIndicatorRuleList = super.list(queryWrapper);
        if (null != dataMetricIndicatorRuleList && dataMetricIndicatorRuleList.size() > 0) {
            dataMetricIndicatorRuleList.forEach(rule -> this.dataMetricIndicatorRuleConditionService.removeById(rule.getId()));
        }
        // 删除指标规则
        return super.remove(queryWrapper);
    }

    @Override
    public List<DataMetricIndicatorRuleDTO> listByIndicatorId(Long indicatorId) {
        List<DataMetricIndicatorRuleDTO> dataMetricIndicatorRuleDTOList = new ArrayList<>();
        LambdaQueryWrapper<DataMetricIndicatorRule> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DataMetricIndicatorRule::getIndicatorId, indicatorId);
        List<DataMetricIndicatorRule> dataMetricIndicatorRuleList = super.list(queryWrapper);
        if (null != dataMetricIndicatorRuleList && dataMetricIndicatorRuleList.size() > 0) {
            dataMetricIndicatorRuleList.forEach(rule -> {
                List<DataMetricIndicatorRuleCondition> dataMetricIndicatorRuleConditionList = this.dataMetricIndicatorRuleConditionService.listByIndicatorRuleId(rule.getId());
                if (null != dataMetricIndicatorRuleConditionList && dataMetricIndicatorRuleConditionList.size() > 0) {
                    DataMetricIndicatorRuleDTO dataMetricIndicatorRuleDTO = new DataMetricIndicatorRuleDTO();
                    dataMetricIndicatorRuleDTO.setRuleId(rule.getRuleId());
                    // 查找指标规则条件集合
                    List<DataMetricIndicatorRuleConditionDTO> indicatorRuleConditionList = new ArrayList<>();
                    dataMetricIndicatorRuleConditionList.forEach(ruleCondition -> {
                        DataMetricIndicatorRuleConditionDTO dataMetricIndicatorRuleConditionDTO = new DataMetricIndicatorRuleConditionDTO();
                        dataMetricIndicatorRuleConditionDTO.setCheckRuleId(ruleCondition.getCheckRuleId());
                        dataMetricIndicatorRuleConditionDTO.setCheckRuleParam(ruleCondition.getCheckRuleParam());
                        dataMetricIndicatorRuleConditionDTO.setScoreType(ruleCondition.getScoreType());
                        dataMetricIndicatorRuleConditionDTO.setScoreType(ruleCondition.getScoreType());
                        dataMetricIndicatorRuleConditionDTO.setScore(ruleCondition.getScore());
                        dataMetricIndicatorRuleConditionDTO.setScoreReason(ruleCondition.getScoreReason());
                        dataMetricIndicatorRuleConditionDTO.setReasonDescribe(ruleCondition.getReasonDescribe());
                        dataMetricIndicatorRuleConditionDTO.setDisposalGuide(ruleCondition.getDisposalGuide());
                        indicatorRuleConditionList.add(dataMetricIndicatorRuleConditionDTO);
                    });
                    dataMetricIndicatorRuleDTO.setIndicatorRuleConditionList(indicatorRuleConditionList);
                    dataMetricIndicatorRuleDTOList.add(dataMetricIndicatorRuleDTO);
                }
            });
        }
        return dataMetricIndicatorRuleDTOList;
    }
}
