package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.DataMetricIndicatorCategoryMapper;
import com.egrand.sweetdata.web.model.dto.DataMetricIndicatorCategorySaveDTO;
import com.egrand.sweetdata.web.model.dto.DataMetricIndicatorCategoryUpdateDTO;
import com.egrand.sweetdata.web.model.entity.DataMetricIndicatorCategory;
import com.egrand.sweetdata.web.model.vo.DataMetricIndicatorCategoryVO;
import com.egrand.sweetdata.web.service.DataMetricIndicatorCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 规则分类Service实现
 */
@Service
@Slf4j
public class DataMetricIndicatorCategoryServiceImpl extends ServiceImpl<DataMetricIndicatorCategoryMapper, DataMetricIndicatorCategory> implements DataMetricIndicatorCategoryService {
    @Override
    public DataMetricIndicatorCategory save(EgdUser egdUser, DataMetricIndicatorCategorySaveDTO indicatorCategorySaveDTO) {
        DataMetricIndicatorCategory dataMetricIndicatorCategory = BeanUtil.toBean(indicatorCategorySaveDTO, DataMetricIndicatorCategory.class);
        dataMetricIndicatorCategory.setAddTime(new Date());
        dataMetricIndicatorCategory.setAddUser(egdUser.getId());
        dataMetricIndicatorCategory.setAddUserName(egdUser.getNickname());
        dataMetricIndicatorCategory.setEditTime(new Date());
        dataMetricIndicatorCategory.setEditUser(egdUser.getId());
        dataMetricIndicatorCategory.setEditUserName(egdUser.getNickname());
        super.save(dataMetricIndicatorCategory);
        return dataMetricIndicatorCategory;
    }

    @Override
    public Boolean update(EgdUser egdUser, String id, DataMetricIndicatorCategoryUpdateDTO indicatorCategoryUpdateDTO) {
        DataMetricIndicatorCategory dataMetricIndicatorCategory = super.getById(id);
        if (dataMetricIndicatorCategory == null) {
            throw new SweetMessageException("分类不存在");
        }
        dataMetricIndicatorCategory.setEditTime(new Date());
        dataMetricIndicatorCategory.setEditUser(egdUser.getId());
        dataMetricIndicatorCategory.setEditUserName(egdUser.getNickname());
        BeanUtil.copyProperties(indicatorCategoryUpdateDTO, dataMetricIndicatorCategory, new CopyOptions().setIgnoreNullValue(true));
        return super.updateById(dataMetricIndicatorCategory);
    }

    @Override
    public Boolean delete(EgdUser egdUser, List<String> ids) {
        if (null == ids || ids.size() == 0)
            return true;
        ids.forEach(id -> {
            DataMetricIndicatorCategory dataMetricIndicatorCategory = super.getById(id);
            if (null != dataMetricIndicatorCategory && this.isHaveChildren(dataMetricIndicatorCategory.getId()))
                throw new SweetMessageException("分类存在子分类，不能删除");
        });
        return super.removeByIds(ids);
    }

    @Override
    public List<DataMetricIndicatorCategory> list(EgdUser egdUser) {
        return super.list();
    }

    @Override
    public List<DataMetricIndicatorCategoryVO> listChildren(EgdUser egdUser, Long parentId) {
        List<DataMetricIndicatorCategory> indicatorCategoryList;
        if (-1 != parentId) {
            LambdaQueryWrapper<DataMetricIndicatorCategory> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(DataMetricIndicatorCategory::getCode);
            queryWrapper.eq(DataMetricIndicatorCategory::getParentId, parentId);
            indicatorCategoryList = super.list(queryWrapper);
        } else {
            LambdaQueryWrapper<DataMetricIndicatorCategory> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(DataMetricIndicatorCategory::getCode);
            queryWrapper.isNull(DataMetricIndicatorCategory::getParentId);
            indicatorCategoryList = super.list(queryWrapper);
        }

        List<DataMetricIndicatorCategoryVO> indicatorCategoryVOList = new ArrayList<>();
        for (int i = 0; i < indicatorCategoryList.size(); i++) {
            DataMetricIndicatorCategory indicatorCategory = indicatorCategoryList.get(i);
            DataMetricIndicatorCategoryVO indicatorCategoryVO = new DataMetricIndicatorCategoryVO();
            BeanUtil.copyProperties(indicatorCategory, indicatorCategoryVO, new CopyOptions().setIgnoreNullValue(true));
            indicatorCategoryVO.setHasChildren(this.isHaveChildren(indicatorCategory.getId()));
            indicatorCategoryVOList.add(indicatorCategoryVO);
        }
        return indicatorCategoryVOList;
    }

    @Override
    public IPage<DataMetricIndicatorCategory> page(EgdUser egdUser, Page<DataMetricIndicatorCategory> page, Long id) {
        LambdaQueryWrapper<DataMetricIndicatorCategory> queryWrapper;
        if (-1 != id) {
            queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(DataMetricIndicatorCategory::getCode);
            queryWrapper.eq(DataMetricIndicatorCategory::getParentId, id);
        } else {
            queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(DataMetricIndicatorCategory::getCode);
            queryWrapper.isNull(DataMetricIndicatorCategory::getParentId);
        }
        return this.baseMapper.selectPage(page, queryWrapper);
    }

    private Boolean isHaveChildren(Long id) {
        LambdaQueryWrapper<DataMetricIndicatorCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DataMetricIndicatorCategory::getParentId, id);
        return super.count(queryWrapper) > 0;
    }
}
