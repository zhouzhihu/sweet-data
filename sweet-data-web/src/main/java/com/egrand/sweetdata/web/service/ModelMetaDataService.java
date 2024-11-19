package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.ModelMetaData;

import java.util.List;

/**
 * 模型结构Service接口
 */
public interface ModelMetaDataService extends IService<ModelMetaData> {

    /**
     * 根据模型ID删除模型结构
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @return 是否成功
     */
    Boolean deleteByModelId(EgdUser egdUser, String modelId);

    /**
     * 根据模型ID获取模型结构
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @return 模型结构列表
     */
    List<ModelMetaData> listByModelId(EgdUser egdUser, String modelId);

    /**
     * 根据模型ID获取模型结构及规则
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @param ruleType 规则类型
     * @return 模型结构列表
     */
    List<ModelMetaData> listRuleByModelId(EgdUser egdUser, String modelId, String ruleType);
}
