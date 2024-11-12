package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.web.mapper.ModelMetaDataRuleMapper;
import com.egrand.sweetdata.web.model.entity.ModelMetaDataRule;
import com.egrand.sweetdata.web.service.ModelMetaDataRuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 模型数据结构绑定规则Service实现
 */
@Service
@Slf4j
public class ModelMetaDataRuleServiceImpl extends ServiceImpl<ModelMetaDataRuleMapper, ModelMetaDataRule> implements ModelMetaDataRuleService {
}
