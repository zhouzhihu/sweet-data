package com.egrand.sweetdata.web.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ModelMetaDataMapper;
import com.egrand.sweetdata.web.model.dto.ModelMetaDataRuleSaveDTO;
import com.egrand.sweetdata.web.model.entity.ModelMetaData;
import com.egrand.sweetdata.web.model.vo.RuleVO;
import com.egrand.sweetdata.web.service.ModelMetaDataRuleService;
import com.egrand.sweetdata.web.service.ModelMetaDataService;
import com.egrand.sweetdata.web.service.RuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ModelMetaDataServiceImpl extends ServiceImpl<ModelMetaDataMapper, ModelMetaData> implements ModelMetaDataService {

    @Autowired
    private ModelMetaDataRuleService modelMetaDataRuleService;

    @Autowired
    private RuleService ruleService;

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

    @Override
    public List<ModelMetaData> listRuleByModelId(EgdUser egdUser, String modelId, String ruleType) {
        List<ModelMetaData> modelMetaDataList = this.listByModelId(egdUser, modelId);
        List<ModelMetaDataRuleSaveDTO> modelMetaDataRuleSaveDTOList = this.modelMetaDataRuleService.listByModelId(egdUser, modelId, ruleType);
        if (null == modelMetaDataList || modelMetaDataList.size() == 0)
            return null;
        if (null == modelMetaDataRuleSaveDTOList || modelMetaDataRuleSaveDTOList.size() == 0)
            return modelMetaDataList;
        for (ModelMetaData modelMetaData : modelMetaDataList) {
            ModelMetaDataRuleSaveDTO curModelMetaDataRule = null;
            for (ModelMetaDataRuleSaveDTO modelMetaDataRuleSaveDTO : modelMetaDataRuleSaveDTOList) {
                if (modelMetaData.getId().equals(modelMetaDataRuleSaveDTO.getColumnId()))
                    curModelMetaDataRule = modelMetaDataRuleSaveDTO;
            }
            if (null != curModelMetaDataRule) {
                JSONObject jsonObject = new JSONObject();
                // 获取基本信息
                jsonObject.putOnce("ruleId", curModelMetaDataRule.getRuleId());
                jsonObject.putOnce("columnId", curModelMetaDataRule.getColumnId());
                jsonObject.putOnce("errorCode", curModelMetaDataRule.getErrorCode());
                jsonObject.putOnce("errorDescription", curModelMetaDataRule.getErrorDescription());
                jsonObject.putOnce("ruleParams", JSONUtil.parseArray(curModelMetaDataRule.getModelMetaDataRuleParameterSaveDTOList()));
                // 获取规则信息
                RuleVO ruleVO = this.ruleService.getById(egdUser, curModelMetaDataRule.getRuleId());
                jsonObject.putOnce("ruleInfo", JSONUtil.parseObj(ruleVO));
                modelMetaData.getRules().put(jsonObject);
            }
        }
        return modelMetaDataList;
    }
}
