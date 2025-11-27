package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.provider.script.vo.DiScriptVO;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.DataMetricIndicatorSaveDTO;
import com.egrand.sweetdata.web.model.dto.DataMetricIndicatorUpdateDTO;
import com.egrand.sweetdata.web.model.entity.DataMetricIndicator;

import java.util.List;

public interface DataMetricIndicatorService extends IService<DataMetricIndicator> {
    /**
     * 保存指标模型指标库
     * @param egdUser 当前用户
     * @param dataMetricIndicatorSaveDTO 标模型指标库保存DTO
     * @return 项目
     */
    DataMetricIndicator save(EgdUser egdUser, DataMetricIndicatorSaveDTO dataMetricIndicatorSaveDTO);

    /**
     * 更新指标模型指标库
     * @param egdUser 当前用户
     * @param id 更新实体ID
     * @param dataMetricIndicatorUpdateDTO 标模型指标库更新DTO
     * @return 是否更新成功
     */
    Boolean update(EgdUser egdUser, Long id, DataMetricIndicatorUpdateDTO dataMetricIndicatorUpdateDTO);

    /**
     * 删除指标模型指标库
     * @param egdUser 当前用户
     * @param ids 项目ID集合
     * @return 是否成功
     */
    Boolean delete(EgdUser egdUser, List<Long> ids);

    /**
     * 获取所有指标模型指标库
     * @param egdUser 当前用户
     * @return 列表
     */
    List<DataMetricIndicator> list(EgdUser egdUser);

    /**
     * 获取指标模型指标库分页信息
     * @param egdUser 当前用户
     * @param page 分页信息
     * @param categoryId 分类id
     * @return 分页信息
     */
    IPage<DataMetricIndicator> page(EgdUser egdUser, Page<DataMetricIndicator> page, Long categoryId);

    /**
     * 自动生成校验脚本
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 生成校验脚本实体
     */
    DiScriptVO indicatorScript(EgdUser egdUser, Long id);

    /**
     * 自动生成校验脚本
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return 是否成功
     */
    Boolean runIndicatorScript(EgdUser egdUser, Long id);
}
