package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.ModelFile;

/**
 * 文件模型Service接口
 */
public interface ModelFileService extends IService<ModelFile> {

    /**
     * 根据模型ID加载实体
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @return 文件模型实体
     */
    ModelFile loadByModelId(EgdUser egdUser, String modelId);

    /**
     * 根据模型ID删除实体
     * @param egdUser 当前用户
     * @param modelId 模型ID
     */
    void removeByModelId(EgdUser egdUser, String modelId);

    /**
     * 根据模型ID更新实体
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @param updateModelFile 需要更新的实体
     * @return 是否成功
     */
    Boolean updateByModelId(EgdUser egdUser, String modelId, ModelFile updateModelFile);
}
