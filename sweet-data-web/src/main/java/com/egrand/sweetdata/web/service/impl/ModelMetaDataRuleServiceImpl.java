package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ModelMetaDataRuleMapper;
import com.egrand.sweetdata.web.model.dto.ModelMetaDataRuleParameterSaveDTO;
import com.egrand.sweetdata.web.model.dto.ModelMetaDataRuleSaveDTO;
import com.egrand.sweetdata.web.model.entity.ModelMetaDataRule;
import com.egrand.sweetdata.web.model.entity.ModelMetaDataRuleParameter;
import com.egrand.sweetdata.web.service.ModelMetaDataRuleParameterService;
import com.egrand.sweetdata.web.service.ModelMetaDataRuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 模型数据结构绑定规则Service实现
 */
@Service
@Slf4j
public class ModelMetaDataRuleServiceImpl extends ServiceImpl<ModelMetaDataRuleMapper, ModelMetaDataRule> implements ModelMetaDataRuleService {

    @Autowired
    private ModelMetaDataRuleParameterService modelMetaDataRuleParameterService;

    @Override
    public List<ModelMetaDataRuleSaveDTO> listByModelId(EgdUser egdUser, String modelId, String ruleType) {
        List<ModelMetaDataRuleSaveDTO> modelMetaDataRuleSaveDTOList = new ArrayList<>();
        QueryWrapper<ModelMetaDataRule> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        queryWrapper.eq("rule_type", ruleType);
        List<ModelMetaDataRule> modelMetaDataRuleList = this.list(queryWrapper);
        if (null == modelMetaDataRuleList || modelMetaDataRuleList.size() == 0)
            return null;
        modelMetaDataRuleList.forEach(modelMetaDataRule -> {
            // 获取规则绑定信息
            ModelMetaDataRuleSaveDTO modelMetaDataRuleSaveDTO = new ModelMetaDataRuleSaveDTO();
            BeanUtil.copyProperties(modelMetaDataRule, modelMetaDataRuleSaveDTO, new CopyOptions().setIgnoreNullValue(true));
            // 获取规则绑定参数信息
            List<ModelMetaDataRuleParameter> modelMetaDataRuleParameterList = this.modelMetaDataRuleParameterService
                    .listByMetaDataRuleId(egdUser, modelMetaDataRule.getId());
            if (null != modelMetaDataRuleParameterList && modelMetaDataRuleParameterList.size() != 0) {
                List<ModelMetaDataRuleParameterSaveDTO> modelMetaDataRuleParameterSaveDTOList = new ArrayList<>();
                modelMetaDataRuleParameterList.forEach(modelMetaDataRuleParameter -> {
                    ModelMetaDataRuleParameterSaveDTO modelMetaDataRuleParameterSaveDTO = new ModelMetaDataRuleParameterSaveDTO();
                    BeanUtil.copyProperties(modelMetaDataRuleParameter, modelMetaDataRuleParameterSaveDTO, new CopyOptions().setIgnoreNullValue(true));
                    modelMetaDataRuleParameterSaveDTOList.add(modelMetaDataRuleParameterSaveDTO);
                });
                modelMetaDataRuleSaveDTO.setModelMetaDataRuleParameterSaveDTOList(modelMetaDataRuleParameterSaveDTOList);
            }
            modelMetaDataRuleSaveDTOList.add(modelMetaDataRuleSaveDTO);
        });
        return modelMetaDataRuleSaveDTOList;
    }

    @Override
    public Boolean removeByModelId(EgdUser egdUser, String modelId, String ruleType, List<String> columnIdList) {
        QueryWrapper<ModelMetaDataRule> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("model_id", modelId);
        queryWrapper.eq("rule_type", ruleType);
        queryWrapper.in("column_id", columnIdList);
        List<ModelMetaDataRule> modelMetaDataRuleList = this.list(queryWrapper);
        if (null == modelMetaDataRuleList || modelMetaDataRuleList.size() == 0)
            return true;
        modelMetaDataRuleList.forEach(modelMetaDataRule -> this.modelMetaDataRuleParameterService
                .removeByMetaDataRuleId(egdUser, modelMetaDataRule.getId()));
        return this.remove(queryWrapper);
    }

    @Override
    public Boolean save(EgdUser egdUser, String modelId, String ruleType, List<ModelMetaDataRuleSaveDTO> modelMetaDataRuleSaveDTOList) {
        if (null == modelMetaDataRuleSaveDTOList && modelMetaDataRuleSaveDTOList.size() == 0)
            return true;
        List<ModelMetaDataRule> modelMetaDataRuleList = new ArrayList<>();
        List<ModelMetaDataRuleParameter> modelMetaDataRuleParameterList = new ArrayList<>();
        modelMetaDataRuleSaveDTOList.forEach(modelMetaDataRuleSaveDTO -> {
            // 新建模型结构绑定规则
            ModelMetaDataRule modelMetaDataRule = new ModelMetaDataRule();
            BeanUtil.copyProperties(modelMetaDataRuleSaveDTO, modelMetaDataRule, new CopyOptions().setIgnoreNullValue(true));
            String modelMetaDataRuleId = StringUtil.generateUniqueId();
            modelMetaDataRule.setId(modelMetaDataRuleId);
            modelMetaDataRule.setModelId(modelId);
            modelMetaDataRule.setRuleType(ruleType);
            modelMetaDataRuleList.add(modelMetaDataRule);
            // 新建模型结构绑定规则
            List<ModelMetaDataRuleParameterSaveDTO> modelMetaDataRuleParameterSaveDTOList = modelMetaDataRuleSaveDTO
                    .getModelMetaDataRuleParameterSaveDTOList();
            if (null != modelMetaDataRuleParameterSaveDTOList) {
                modelMetaDataRuleParameterSaveDTOList.forEach(modelMetaDataRuleParameterSaveDTO -> {
                    ModelMetaDataRuleParameter modelMetaDataRuleParameter = new ModelMetaDataRuleParameter();
                    BeanUtil.copyProperties(modelMetaDataRuleParameterSaveDTO, modelMetaDataRuleParameter, new CopyOptions().setIgnoreNullValue(true));
                    modelMetaDataRuleParameter.setId(StringUtil.generateUniqueId());
                    modelMetaDataRuleParameter.setMetadataRuleId(modelMetaDataRuleId);
                    modelMetaDataRuleParameterList.add(modelMetaDataRuleParameter);
                });
            }
        });
        if (modelMetaDataRuleList.size() != 0)
            this.saveBatch(modelMetaDataRuleList);
        if (modelMetaDataRuleParameterList.size() != 0)
            this.modelMetaDataRuleParameterService.saveBatch(modelMetaDataRuleParameterList);
        return true;
    }
}
