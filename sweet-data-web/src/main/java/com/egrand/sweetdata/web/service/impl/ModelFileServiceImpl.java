package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ModelFileMapper;
import com.egrand.sweetdata.web.model.entity.ModelFile;
import com.egrand.sweetdata.web.service.ModelFileService;
import org.springframework.stereotype.Service;

/**
 * 文件模型Service实现
 */
@Service
public class ModelFileServiceImpl extends ServiceImpl<ModelFileMapper, ModelFile> implements ModelFileService {
    @Override
    public ModelFile loadByModelId(EgdUser egdUser, String modelId) {
        QueryWrapper<ModelFile> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        return this.baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void removeByModelId(EgdUser egdUser, String modelId) {
        QueryWrapper<ModelFile> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        this.baseMapper.delete(queryWrapper);
    }

    @Override
    public Boolean updateByModelId(EgdUser egdUser, String modelId, ModelFile updateModelFile) {
        ModelFile modelFile = this.loadByModelId(egdUser, modelId);
        BeanUtil.copyProperties(updateModelFile, modelFile, new CopyOptions().setIgnoreNullValue(true));
        UpdateWrapper<ModelFile> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("model_id", modelId);
        return this.update(modelFile, updateWrapper);
    }
}
