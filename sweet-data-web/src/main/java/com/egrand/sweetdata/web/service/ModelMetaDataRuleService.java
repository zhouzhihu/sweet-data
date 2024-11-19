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
     * 根据模型ID和规则类型删除所有绑定规则及参数
     * @param egdUser 当前用户
     * @param modelId 模型Id
     * @param ruleType 规则类型
     * @param columnIdList 列ID
     * @return 是否成功
     */
    Boolean removeByModelId(EgdUser egdUser, String modelId, String ruleType, List<String> columnIdList);

    /**
     * 保存模型结构绑定规则和参数
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @param ruleType 规则类型
     * @param modelMetaDataRuleSaveDTOList 保存实体
     * @return 是否成功
     */
    Boolean save(EgdUser egdUser, String modelId, String ruleType, List<ModelMetaDataRuleSaveDTO> modelMetaDataRuleSaveDTOList);
}
