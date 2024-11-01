package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ModelMetaDataMapper;
import com.egrand.sweetdata.web.model.entity.ModelMetaData;
import com.egrand.sweetdata.web.service.ModelMetaDataService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ModelMetaDataServiceImpl extends ServiceImpl<ModelMetaDataMapper, ModelMetaData> implements ModelMetaDataService {

    @Override
    public Boolean deleteByModelId(EgdUser egdUser, String modelId) {
        LambdaQueryWrapper<ModelMetaData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ModelMetaData::getModelId, modelId);
        return super.remove(queryWrapper);
    }

    @Override
    public List<ModelMetaData> listByModelId(EgdUser egdUser, String modelId) {
        LambdaQueryWrapper<ModelMetaData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ModelMetaData::getModelId, modelId);
        queryWrapper.orderByAsc(ModelMetaData::getOrderNo);
        return super.list(queryWrapper);
    }
}
