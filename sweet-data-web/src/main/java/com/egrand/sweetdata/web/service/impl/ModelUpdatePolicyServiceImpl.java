package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ModelUpdatePolicyMapper;
import com.egrand.sweetdata.web.model.entity.ModelUpdatePolicy;
import com.egrand.sweetdata.web.service.ModelUpdatePolicyService;
import org.springframework.stereotype.Service;

/**
 * 模型更新策略Service实现
 */
@Service
public class ModelUpdatePolicyServiceImpl extends ServiceImpl<ModelUpdatePolicyMapper, ModelUpdatePolicy> implements ModelUpdatePolicyService {

    @Override
    public ModelUpdatePolicy loadByModelId(EgdUser egdUser, String modelId) {
        QueryWrapper<ModelUpdatePolicy> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        return this.baseMapper.selectOne(queryWrapper);
    }
}
