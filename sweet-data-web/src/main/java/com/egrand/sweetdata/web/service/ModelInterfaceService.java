package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.ModelInterface;

/**
 * 接口模型Service接口
 */
public interface ModelInterfaceService extends IService<ModelInterface> {

    /**
     * 根据模型ID加载实体
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @return 接口模型实体
     */
    ModelInterface loadByModelId(EgdUser egdUser, String modelId);

    /**
     * 根据模型ID删除实体
     * @param egdUser 当前用户
     * @param modelId 模型ID
     */
    void removeByModelId(EgdUser egdUser, String modelId);
}
