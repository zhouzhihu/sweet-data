package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.RuleParameter;

import java.util.List;

/**
 * 规则参数Service
 */
public interface RuleParameterService extends IService<RuleParameter> {

    /**
     * 根据规则ID删除参数
     * @param ruleId 规则列表
     * @return 是否成功
     */
    Boolean deleteByRuleId(String ruleId);

    /**
     * 根据规则ID获取规则参数列表
     * @param ruleId 规则ID
     * @return 参数列表
     */
    List<RuleParameter> listByRuleId(String ruleId);
}
