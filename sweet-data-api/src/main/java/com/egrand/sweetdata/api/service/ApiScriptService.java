package com.egrand.sweetdata.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.api.model.entity.ApiScript;

/**
 * Api脚本服务类
 */
public interface ApiScriptService extends IService<ApiScript> {
    /**
     * 加载ApiScript
     * @param apiId api id
     * @return
     */
    ApiScript loadByApiId(Long apiId);

    /**
     * 根据接口ID删除
     * @param apiId 接口ID
     * @return
     */
    Boolean deleteByApiId(Long apiId);

    /**
     * 根据接口ID更新脚本内容
     * @param apiId 接口ID
     * @param script 脚本内容
     * @return
     */
    Boolean saveOrUpdate(Long apiId, String script);
}
