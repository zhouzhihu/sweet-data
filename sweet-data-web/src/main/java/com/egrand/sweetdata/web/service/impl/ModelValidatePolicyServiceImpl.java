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
import com.egrand.sweetdata.web.model.dto.ModelMetaDataRuleSaveDTO;
import com.egrand.sweetdata.web.model.dto.ModelValidatePolicySaveDTO;
import com.egrand.sweetdata.web.model.entity.ModelMetaDataRule;
import com.egrand.sweetdata.web.model.entity.ModelValidatePolicy;
import com.egrand.sweetdata.web.model.entity.Repository;
import com.egrand.sweetdata.web.model.vo.ModelValidatePolicyVO;
import com.egrand.sweetdata.web.service.ModelMetaDataRuleService;
import com.egrand.sweetdata.web.service.ModelValidatePolicyService;
import com.egrand.sweetdata.web.service.RepositoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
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

    @Autowired
    private ModelMetaDataRuleService modelMetaDataRuleService;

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
    public ModelValidatePolicyVO getModelValidatePolicy(EgdUser egdUser, String id) {
        ModelValidatePolicyVO modelValidatePolicyVO = new ModelValidatePolicyVO();
        modelValidatePolicyVO.setModelId(id);
        //查找模型校验基本配置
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
        BeanUtil.copyProperties(modelValidatePolicy, modelValidatePolicyVO, new CopyOptions().setIgnoreNullValue(true));
        return modelValidatePolicyVO;
    }

    @Override
    @Transactional
    public Boolean saveOrUpdateModelValidatePolicy(EgdUser egdUser, String modelId, ModelValidatePolicySaveDTO modelValidatePolicySaveDTO) {
        // 保存或更新模型校验策略
        ModelValidatePolicy modelValidatePolicy = this.loadByModelId(egdUser, modelId);
        if (null == modelValidatePolicy) {
            modelValidatePolicy = new ModelValidatePolicy();
            BeanUtil.copyProperties(modelValidatePolicySaveDTO, modelValidatePolicy, new CopyOptions().setIgnoreNullValue(true));
            modelValidatePolicy.setModelId(modelId);
            this.save(modelValidatePolicy);
        } else {
            BeanUtil.copyProperties(modelValidatePolicySaveDTO, modelValidatePolicy, new CopyOptions().setIgnoreNullValue(true));
            UpdateWrapper<ModelValidatePolicy> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("model_id", modelId);
            this.update(modelValidatePolicy, updateWrapper);
        }
        return true;
    }

    public Boolean saveModelColumnRule(EgdUser egdUser, String modelId, List<ModelMetaDataRuleSaveDTO> modelMetaDataRuleSaveDTOList) {
        // 先删除所有的校验规则和参数，再保存模型结构绑定规则和参数
        if (null == modelMetaDataRuleSaveDTOList || modelMetaDataRuleSaveDTOList.size() == 0)
            return true;
        List<String> columnIdList = new ArrayList<>();
        for (ModelMetaDataRuleSaveDTO modelMetaDataRuleSaveDTO : modelMetaDataRuleSaveDTOList) {
            columnIdList.add(modelMetaDataRuleSaveDTO.getColumnId());
        }
        this.modelMetaDataRuleService.removeByModelId(egdUser, modelId, ModelMetaDataRule.RULE_TYPE_CHECK, columnIdList);
        this.modelMetaDataRuleService.save(egdUser, modelId, ModelMetaDataRule.RULE_TYPE_CHECK, modelMetaDataRuleSaveDTOList);
        return true;
    }
}
