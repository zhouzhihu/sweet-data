package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.ModelMetaDataRuleSaveDTO;
import com.egrand.sweetdata.web.model.dto.ModelValidatePolicySaveDTO;
import com.egrand.sweetdata.web.model.entity.ModelValidatePolicy;
import com.egrand.sweetdata.web.model.vo.ModelValidatePolicyVO;

import java.util.List;

/**
 * 模型校验策略Service接口
 */
public interface ModelValidatePolicyService extends IService<ModelValidatePolicy> {

    /**
     * 根据模型ID加载实体
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @return 模型更新策略
     */
    ModelValidatePolicy loadByModelId(EgdUser egdUser, String modelId);

    /**
     * 根据模型ID删除实体
     * @param egdUser 当前用户
     * @param modelId 模型ID
     */
    void removeByModelId(EgdUser egdUser, String modelId);

    /**
     * 获取模型更新策略
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @return 模型更新策略
     */
    ModelValidatePolicyVO getModelValidatePolicy(EgdUser egdUser, String modelId);

    /**
     * 保存模型更新策略
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @param modelValidatePolicySaveDTO 模型更新DTO
     * @return 是否成功
     */
    Boolean saveOrUpdateModelValidatePolicy(EgdUser egdUser, String modelId, ModelValidatePolicySaveDTO modelValidatePolicySaveDTO);

    /**
     * 保存模型列绑定规则
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @param modelMetaDataRuleSaveDTOList 模型列规则
     * @return
     */
    Boolean saveModelColumnRule(EgdUser egdUser, String modelId, List<ModelMetaDataRuleSaveDTO> modelMetaDataRuleSaveDTOList);
}
