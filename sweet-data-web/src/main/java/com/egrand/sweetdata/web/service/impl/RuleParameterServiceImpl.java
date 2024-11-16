package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.web.mapper.RuleParameterMapper;
import com.egrand.sweetdata.web.model.entity.RuleParameter;
import com.egrand.sweetdata.web.service.RuleParameterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 规则参数Service实现
 */
@Service
@Slf4j
public class RuleParameterServiceImpl extends ServiceImpl<RuleParameterMapper, RuleParameter> implements RuleParameterService {

    @Override
    public Boolean deleteByRuleId(String ruleId) {
        LambdaQueryWrapper<RuleParameter> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RuleParameter::getRuleId, ruleId);
        return super.remove(queryWrapper);
    }

    @Override
    public List<RuleParameter> listByRuleId(String ruleId) {
        LambdaQueryWrapper<RuleParameter> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RuleParameter::getRuleId, ruleId);
        return super.list(queryWrapper);
    }

}
