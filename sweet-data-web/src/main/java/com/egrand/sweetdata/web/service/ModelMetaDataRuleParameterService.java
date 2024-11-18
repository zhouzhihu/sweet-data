package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.ModelMetaDataRuleParameter;

import java.util.List;

/**
 * 模型数据结构绑定规则参数Service
 */
public interface ModelMetaDataRuleParameterService extends IService<ModelMetaDataRuleParameter> {

    /**
     * 根据规则绑定ID查找规则绑定参数
     * @param egdUser 当前用户
     * @param metadataRuleId 规则绑定ID
     * @return 规则参数列表
     */
    List<ModelMetaDataRuleParameter> listByMetaDataRuleId(EgdUser egdUser, String metadataRuleId);

    /**
     * 根据规则绑定ID删除规则绑定参数
     * @param egdUser 当前用户
     * @param metadataRuleId 规则绑定ID
     * @return 是否成功
     */
    Boolean removeByMetaDataRuleId(EgdUser egdUser, String metadataRuleId);
}
