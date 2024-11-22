package com.egrand.sweetdata.api.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.api.mapper.ApiScriptMapper;
import com.egrand.sweetdata.api.model.entity.ApiScript;
import com.egrand.sweetdata.api.service.ApiScriptService;
import org.springframework.stereotype.Service;

/**
 * API脚本 服务实现类
 */
@Service
public class ApiScriptServiceImpl extends ServiceImpl<ApiScriptMapper, ApiScript> implements ApiScriptService {

    @Override
    public ApiScript loadByApiId(Long apiId) {
        QueryWrapper<ApiScript> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ApiScript::getApiId, apiId);
        return this.getOne(queryWrapper);
    }

    @Override
    public Boolean deleteByApiId(Long apiId) {
        QueryWrapper<ApiScript> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ApiScript::getApiId, apiId);
        return this.remove(queryWrapper);
    }

    @Override
    public Boolean saveOrUpdate(Long apiId, String script) {
        ApiScript apiScript = new ApiScript();
        apiScript.setApiId(apiId);
        apiScript.setScript(script);
        this.deleteByApiId(apiId);
        this.save(apiScript);
        return true;
    }
}
