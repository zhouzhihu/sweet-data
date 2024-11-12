package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.web.mapper.ModelMetaDataRuleParameterMapper;
import com.egrand.sweetdata.web.model.entity.ModelMetaDataRuleParameter;
import com.egrand.sweetdata.web.service.ModelMetaDataRuleParameterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 模型数据结构绑定规则参数Service实现
 */
@Service
@Slf4j
public class ModelMetaDataRuleParameterServiceImpl extends ServiceImpl<ModelMetaDataRuleParameterMapper, ModelMetaDataRuleParameter>
        implements ModelMetaDataRuleParameterService {
}
