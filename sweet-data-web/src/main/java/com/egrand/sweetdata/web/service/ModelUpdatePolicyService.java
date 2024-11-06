package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.ModelUpdatePolicyUpdateDTO;
import com.egrand.sweetdata.web.model.entity.ModelUpdatePolicy;

/**
 * 模型更新策略Service接口
 */
public interface ModelUpdatePolicyService extends IService<ModelUpdatePolicy> {

    /**
     * 根据模型ID加载实体
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @return 模型更新策略
     */
    ModelUpdatePolicy loadByModelId(EgdUser egdUser, String modelId);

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
    ModelUpdatePolicy getModelUpdatePolicy(EgdUser egdUser, String modelId);

    /**
     * 保存模型更新策略
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @param modelUpdatePolicyUpdateDTO 模型更新DTO
     * @return 是否成功
     */
    Boolean updateModelUpdatePolicy(EgdUser egdUser, String modelId, ModelUpdatePolicyUpdateDTO modelUpdatePolicyUpdateDTO);
}
