package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.DataMetricIndicatorCategorySaveDTO;
import com.egrand.sweetdata.web.model.dto.DataMetricIndicatorCategoryUpdateDTO;
import com.egrand.sweetdata.web.model.entity.DataMetricIndicatorCategory;
import com.egrand.sweetdata.web.model.vo.DataMetricIndicatorCategoryVO;

import java.util.List;

/**
 * 指标分类Service
 */
public interface DataMetricIndicatorCategoryService extends IService<DataMetricIndicatorCategory> {
    /**
     * 保存分类
     * @param egdUser 当前用户
     * @param dataMetricIndicatorCategorySaveDTO 分类信息
     * @return 分类
     */
    DataMetricIndicatorCategory save(EgdUser egdUser, DataMetricIndicatorCategorySaveDTO dataMetricIndicatorCategorySaveDTO);

    /**
     * 更新分类
     * @param egdUser 当前用户
     * @param id 更新实体ID
     * @param dataMetricIndicatorCategoryUpdateDTO 分类信息
     * @return 是否更新成功
     */
    Boolean update(EgdUser egdUser, String id, DataMetricIndicatorCategoryUpdateDTO dataMetricIndicatorCategoryUpdateDTO);

    /**
     * 删除分类
     * @param egdUser 当前用户
     * @param ids ID集合
     * @return 是否成功
     */
    Boolean delete(EgdUser egdUser, List<String> ids);

    /**
     * 获取所有分类
     * @param egdUser 当前用户
     * @return 列表
     */
    List<DataMetricIndicatorCategory> list(EgdUser egdUser);

    /**
     * 获取子分类
     * @param egdUser 当前用户
     * @param parentId 父分类ID
     * @return 子分类
     */
    List<DataMetricIndicatorCategoryVO> listChildren(EgdUser egdUser, Long parentId);

    /**
     * 获取分类分页信息
     * @param egdUser 当前用户
     * @param page 分页信息
     * @param id 分类id
     * @return 分页信息
     */
    IPage<DataMetricIndicatorCategory> page(EgdUser egdUser, Page<DataMetricIndicatorCategory> page, Long id);
}
