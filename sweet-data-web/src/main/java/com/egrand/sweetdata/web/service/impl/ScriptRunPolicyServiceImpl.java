package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.web.mapper.ScriptRunPolicyMapper;
import com.egrand.sweetdata.web.model.entity.ScriptRunPolicy;
import com.egrand.sweetdata.web.service.ScriptRunPolicyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 数据库连接Service实现
 */
@Service
public class ScriptRunPolicyServiceImpl extends ServiceImpl<ScriptRunPolicyMapper, ScriptRunPolicy> implements ScriptRunPolicyService {

    @Autowired
    private ScriptRunPolicyMapper scriptRunPolicyMapper;

    @Override
    public ScriptRunPolicy loadByScriptId(String scriptId) {
        QueryWrapper<ScriptRunPolicy> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("script_id", scriptId);
        return this.scriptRunPolicyMapper.selectOne(queryWrapper);
    }

    @Override
    public ScriptRunPolicy loadByModelId(String modelId) {
        QueryWrapper<ScriptRunPolicy> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        return this.scriptRunPolicyMapper.selectOne(queryWrapper);
    }
}
