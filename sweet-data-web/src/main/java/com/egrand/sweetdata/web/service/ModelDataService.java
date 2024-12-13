package com.egrand.sweetdata.web.service;

import com.egrand.sweetapi.core.model.PageResult;
import com.egrand.sweetdata.core.page.PageParams;
import com.egrand.sweetdata.core.web.EgdUser;

import java.util.List;
import java.util.Map;

/**
 * 模型数据服务接口
 */
public interface ModelDataService {

    /**
     * 获取预览模型数据列表
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 模型数据列表
     */
    List<Map<String, Object>> listModelData(EgdUser egdUser, Long id);

    /**
     * 获取预览模型数据分页信息
     * @param egdUser 当前用户
     * @param id 模型ID
     * @param pageParams 分页参数
     * @return
     */
    PageResult getModelDataPage(EgdUser egdUser, Long id, PageParams pageParams);

    /**
     * 获取模型源数据未同步数据行数
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return
     */
    int getModelSourceDataRows(EgdUser egdUser, Long id);
}
