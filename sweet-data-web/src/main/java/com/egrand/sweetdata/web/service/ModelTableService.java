package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.ModelTable;

/**
 * 表格模型Service接口
 */
public interface ModelTableService extends IService<ModelTable> {

    /**
     * 根据模型ID加载实体
     * @param egdUser 当前用户
     * @param modelId 模型ID
     * @return 表格模型实体
     */
    ModelTable loadByModelId(EgdUser egdUser, String modelId);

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
     * @param updateModelTable 需要更新的实体
     * @return 是否成功
     */
    Boolean updateByModelId(EgdUser egdUser, String modelId, ModelTable updateModelTable);
}
