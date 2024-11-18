package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.repository.dto.RepositoryCategoryBaseDTO;
import com.egrand.sweetdata.core.provider.repository.service.RepositoryProviderService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ModelValidatePolicyMapper;
import com.egrand.sweetdata.web.model.dto.ModelValidatePolicyUpdateDTO;
import com.egrand.sweetdata.web.model.entity.ModelValidatePolicy;
import com.egrand.sweetdata.web.model.entity.Repository;
import com.egrand.sweetdata.web.service.ModelValidatePolicyService;
import com.egrand.sweetdata.web.service.RepositoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 模型校验策略Service实现
 */
@Service
public class ModelValidatePolicyServiceImpl extends ServiceImpl<ModelValidatePolicyMapper, ModelValidatePolicy> implements ModelValidatePolicyService {

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private RepositoryProviderService repositoryProviderService;

    @Override
    public ModelValidatePolicy loadByModelId(EgdUser egdUser, String modelId) {
        QueryWrapper<ModelValidatePolicy> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        return this.baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void removeByModelId(EgdUser egdUser, String modelId) {
        QueryWrapper<ModelValidatePolicy> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        this.baseMapper.delete(queryWrapper);
    }

    @Override
    public ModelValidatePolicy getModelValidatePolicy(EgdUser egdUser, String id) {
        ModelValidatePolicy modelValidatePolicy = this.loadByModelId(egdUser, id);
        Repository repository = this.repositoryService.loadById(modelValidatePolicy.getRepositoryId());
        if (null != repository)
            modelValidatePolicy.setRepositoryName(repository.getRepName());
        RepositoryCategoryBaseDTO repositoryCategoryBaseDTO = new RepositoryCategoryBaseDTO();
        repositoryCategoryBaseDTO.setRepId(modelValidatePolicy.getRepositoryId());
        repositoryCategoryBaseDTO.setDirId(modelValidatePolicy.getDirId());
        try {
            if (StrUtil.isNotEmpty(modelValidatePolicy.getRepositoryId()) && StrUtil.isNotEmpty(modelValidatePolicy.getDirId())) {
                List<String> resultList = this.repositoryProviderService.getCategory(repositoryCategoryBaseDTO);
                if (null != resultList && resultList.size() == 3)
                    modelValidatePolicy.setDirName(resultList.get(1));
            }
        } catch (Exception e) {
            throw new SweetMessageException("资源库目录查询异常，执行失败！");
        }
        return modelValidatePolicy;
    }

    @Override
    public Boolean updateModelValidatePolicy(EgdUser egdUser, String modelId, ModelValidatePolicyUpdateDTO modelValidatePolicyUpdateDTO) {
        ModelValidatePolicy modelValidatePolicy = this.loadByModelId(egdUser, modelId);
        BeanUtil.copyProperties(modelValidatePolicyUpdateDTO, modelValidatePolicy, new CopyOptions().setIgnoreNullValue(true));
        UpdateWrapper<ModelValidatePolicy> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("model_id", modelId);
        return this.update(modelValidatePolicy, updateWrapper);
    }
}
