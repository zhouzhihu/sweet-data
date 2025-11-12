package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.DataMetricIndicatorPolicySaveDTO;
import com.egrand.sweetdata.web.model.entity.DataMetricIndicatorPolicy;
import com.egrand.sweetdata.web.model.vo.DataMetricIndicatorPolicyVO;

/**
 * 指标策略Service接口
 */
public interface DataMetricIndicatorPolicyService extends IService<DataMetricIndicatorPolicy> {

    /**
     * 根据指标ID加载实体
     * @param egdUser 当前用户
     * @param indicatorId 指标ID
     * @return 指标策略
     */
    DataMetricIndicatorPolicy loadByIndicatorId(EgdUser egdUser, Long indicatorId);

    /**
     * 根据模型ID删除实体
     * @param egdUser 当前用户
     * @param indicatorId 指标ID
     */
    void removeByIndicatorId(EgdUser egdUser, Long indicatorId);

    /**
     * 获取指标策略
     * @param egdUser 当前用户
     * @param indicatorId 指标ID
     * @return 指标策略
     */
    DataMetricIndicatorPolicyVO getDataMetricIndicatorPolicy(EgdUser egdUser, Long indicatorId);

    /**
     * 保存指标策略
     * @param egdUser 当前用户
     * @param indicatorId 指标ID
     * @param dataMetricIndicatorPolicySaveDTO 指标策略DTO
     * @return 是否成功
     */
    Boolean saveOrUpdateDataMetricIndicatorPolicy(EgdUser egdUser, Long indicatorId, DataMetricIndicatorPolicySaveDTO dataMetricIndicatorPolicySaveDTO);
}
