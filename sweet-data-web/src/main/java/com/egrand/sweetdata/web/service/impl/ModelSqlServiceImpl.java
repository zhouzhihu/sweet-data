package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ModelSqlMapper;
import com.egrand.sweetdata.web.model.entity.ModelSql;
import com.egrand.sweetdata.web.service.ModelSqlService;
import org.springframework.stereotype.Service;

/**
 * SQL模型Service实现
 */
@Service
public class ModelSqlServiceImpl extends ServiceImpl<ModelSqlMapper, ModelSql> implements ModelSqlService {
    @Override
    public ModelSql loadByModelId(EgdUser egdUser, String modelId) {
        QueryWrapper<ModelSql> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        return this.baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void removeByModelId(EgdUser egdUser, String modelId) {
        QueryWrapper<ModelSql> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        this.baseMapper.delete(queryWrapper);
    }
}
