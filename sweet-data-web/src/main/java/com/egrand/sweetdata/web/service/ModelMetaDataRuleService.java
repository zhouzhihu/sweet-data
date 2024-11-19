package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.ModelMetaDataRuleSaveDTO;
import com.egrand.sweetdata.web.model.entity.ModelMetaDataRule;

import java.util.List;

/**
 * 模型数据结构绑定规则Service
 */
public interface ModelMetaDataRuleService extends IService<ModelMetaDataRule> {

    /**
     * 根据模型ID和规则类型加载规则和参数配置
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @param ruleType 规则类型
     * @return 规则和对应参数列表
     */
    List<ModelMetaDataRuleSaveDTO> listByModelId(EgdUser egdUser, String modelId, String ruleType);

    /**
     * 保存模型列绑定规则
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @param modelMetaDataRuleSaveDTOList 模型列规则
     * @return
     */
    Boolean saveModelColumnRule(EgdUser egdUser, String modelId, List<ModelMetaDataRuleSaveDTO> modelMetaDataRuleSaveDTOList);

    /**
     * 删除指定ID的规则绑定
     * @param egdUser 当前用户
     * @param id 规则绑定ID
     * @return
     */
    Boolean removeModelColumnRule(EgdUser egdUser, String id);
}
