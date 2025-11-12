package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.DataMetricRuleSaveDTO;
import com.egrand.sweetdata.web.model.dto.DataMetricRuleUpdateDTO;
import com.egrand.sweetdata.web.model.entity.DataMetricRule;

import java.util.List;

public interface DataMetricRuleService extends IService<DataMetricRule> {
    /**
     * 保存指标模型规则库
     * @param egdUser 当前用户
     * @param dataMetricRuleSaveDTO 指标模型规则库保存DTO
     * @return 项目
     */
    DataMetricRule save(EgdUser egdUser, DataMetricRuleSaveDTO dataMetricRuleSaveDTO);

    /**
     * 更新指标模型规则库
     * @param egdUser 当前用户
     * @param id 更新实体ID
     * @param dataMetricRuleUpdateDTO 指标模型规则库更新DTO
     * @return 是否更新成功
     */
    Boolean update(EgdUser egdUser, Long id, DataMetricRuleUpdateDTO dataMetricRuleUpdateDTO);

    /**
     * 删除指标模型规则库
     * @param egdUser 当前用户
     * @param ids 项目ID集合
     * @return 是否成功
     */
    Boolean delete(EgdUser egdUser, List<Long> ids);

    /**
     * 获取所有指标模型规则库
     * @param egdUser 当前用户
     * @return 列表
     */
    List<DataMetricRule> list(EgdUser egdUser);

    /**
     * 获取指标模型规则库分页信息
     * @param egdUser 当前用户
     * @param page 分页信息
     * @param categoryId 分类id
     * @return 分页信息
     */
    IPage<DataMetricRule> page(EgdUser egdUser, Page<DataMetricRule> page, Long categoryId);
}
