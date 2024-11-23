package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.ModelApiSaveDTO;
import com.egrand.sweetdata.web.model.dto.ModelApiUpdateDTO;
import com.egrand.sweetdata.web.model.entity.ModelApi;
import com.egrand.sweetdata.web.model.vo.ModelApiVO;

import java.util.List;

/**
 * 模型API服务Service
 */
public interface ModelApiService extends IService<ModelApi> {

    /**
     * 保存模型API
     * @param egdUser 当前用户
     * @param modelApiSaveDTO 模型API保存DTO
     * @return 保存后模型API信息
     */
    ModelApiVO save(EgdUser egdUser, ModelApiSaveDTO modelApiSaveDTO);

    /**
     * 根据apiId获取模型API信息
     * @param egdUser 当前用户
     * @param apiId 接口ID
     * @return 模型API信息
     */
    ModelApiVO loadByApiId(EgdUser egdUser, Long apiId);

    /**
     * 删除模型API
     * @param egdUser 当前用户
     * @param apiIdList API ID列表
     * @return 是否成功
     */
    Boolean delete(EgdUser egdUser, List<Long> apiIdList);
}
