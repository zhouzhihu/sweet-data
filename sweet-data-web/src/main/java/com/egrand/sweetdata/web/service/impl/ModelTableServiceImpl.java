package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ModelTableMapper;
import com.egrand.sweetdata.web.model.entity.ModelTable;
import com.egrand.sweetdata.web.service.ModelTableService;
import org.springframework.stereotype.Service;

/**
 * 表格模型Service实现
 */
@Service
public class ModelTableServiceImpl extends ServiceImpl<ModelTableMapper, ModelTable> implements ModelTableService {

    @Override
    public ModelTable loadByModelId(EgdUser egdUser, String modelId) {
        QueryWrapper<ModelTable> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        return this.baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void removeByModelId(EgdUser egdUser, String modelId) {
        QueryWrapper<ModelTable> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        this.baseMapper.delete(queryWrapper);
    }

    @Override
    public Boolean updateByModelId(EgdUser egdUser, String modelId, ModelTable updateModelTable) {
        ModelTable modelTable = this.loadByModelId(egdUser, modelId);
        BeanUtil.copyProperties(updateModelTable, modelTable, new CopyOptions().setIgnoreNullValue(true));
        UpdateWrapper<ModelTable> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("model_id", modelId);
        return this.update(modelTable, updateWrapper);
    }
}
