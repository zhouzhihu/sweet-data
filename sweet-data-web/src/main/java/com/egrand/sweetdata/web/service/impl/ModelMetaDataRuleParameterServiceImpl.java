package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ModelMetaDataRuleParameterMapper;
import com.egrand.sweetdata.web.model.entity.ModelMetaDataRuleParameter;
import com.egrand.sweetdata.web.service.ModelMetaDataRuleParameterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 模型数据结构绑定规则参数Service实现
 */
@Service
@Slf4j
public class ModelMetaDataRuleParameterServiceImpl extends ServiceImpl<ModelMetaDataRuleParameterMapper, ModelMetaDataRuleParameter>
        implements ModelMetaDataRuleParameterService {

    @Override
    public List<ModelMetaDataRuleParameter> listByMetaDataRuleId(EgdUser egdUser, String metadataRuleId) {
        QueryWrapper<ModelMetaDataRuleParameter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("metadata_rule_id", metadataRuleId);
        return this.list(queryWrapper);
    }

    @Override
    public Boolean removeByMetaDataRuleId(EgdUser egdUser, String metadataRuleId) {
        QueryWrapper<ModelMetaDataRuleParameter> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("metadata_rule_id", metadataRuleId);
        return this.remove(queryWrapper);
    }
}
