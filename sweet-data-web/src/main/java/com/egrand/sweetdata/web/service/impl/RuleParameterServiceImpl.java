package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.web.mapper.RuleParameterMapper;
import com.egrand.sweetdata.web.model.entity.RuleParameter;
import com.egrand.sweetdata.web.service.RuleParameterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 规则参数Service实现
 */
@Service
@Slf4j
public class RuleParameterServiceImpl extends ServiceImpl<RuleParameterMapper, RuleParameter> implements RuleParameterService {
}
