package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.DataMetricRuleCategoryMapper;
import com.egrand.sweetdata.web.model.dto.DataMetricRuleCategorySaveDTO;
import com.egrand.sweetdata.web.model.dto.DataMetricRuleCategoryUpdateDTO;
import com.egrand.sweetdata.web.model.entity.DataMetricRuleCategory;
import com.egrand.sweetdata.web.model.vo.DataMetricRuleCategoryVO;
import com.egrand.sweetdata.web.service.DataMetricRuleCategoryService;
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
public class DataMetricRuleCategoryServiceImpl extends ServiceImpl<DataMetricRuleCategoryMapper, DataMetricRuleCategory> implements DataMetricRuleCategoryService {
    @Override
    public DataMetricRuleCategory save(EgdUser egdUser, DataMetricRuleCategorySaveDTO ruleCategorySaveDTO) {
        DataMetricRuleCategory dataMetricRuleCategory = BeanUtil.toBean(ruleCategorySaveDTO, DataMetricRuleCategory.class);
        dataMetricRuleCategory.setAddTime(new Date());
        dataMetricRuleCategory.setAddUser(egdUser.getId());
        dataMetricRuleCategory.setAddUserName(egdUser.getNickname());
        dataMetricRuleCategory.setEditTime(new Date());
        dataMetricRuleCategory.setEditUser(egdUser.getId());
        dataMetricRuleCategory.setEditUserName(egdUser.getNickname());
        super.save(dataMetricRuleCategory);
        return dataMetricRuleCategory;
    }

    @Override
    public Boolean update(EgdUser egdUser, String id, DataMetricRuleCategoryUpdateDTO ruleCategoryUpdateDTO) {
        DataMetricRuleCategory dataMetricRuleCategory = super.getById(id);
        if (dataMetricRuleCategory == null) {
            throw new SweetMessageException("分类不存在");
        }
        dataMetricRuleCategory.setEditTime(new Date());
        dataMetricRuleCategory.setEditUser(egdUser.getId());
        dataMetricRuleCategory.setEditUserName(egdUser.getNickname());
        BeanUtil.copyProperties(ruleCategoryUpdateDTO, dataMetricRuleCategory, new CopyOptions().setIgnoreNullValue(true));
        return super.updateById(dataMetricRuleCategory);
    }

    @Override
    public Boolean delete(EgdUser egdUser, List<String> ids) {
        if (null == ids || ids.size() == 0)
            return true;
        ids.forEach(id -> {
            DataMetricRuleCategory dataMetricRuleCategory = super.getById(id);
            if (null != dataMetricRuleCategory && this.isHaveChildren(dataMetricRuleCategory.getId()))
                throw new SweetMessageException("分类存在子分类，不能删除");
        });
        return super.removeByIds(ids);
    }

    @Override
    public List<DataMetricRuleCategory> list(EgdUser egdUser) {
        return super.list();
    }

    @Override
    public List<DataMetricRuleCategoryVO> listChildren(EgdUser egdUser, Long parentId) {
        List<DataMetricRuleCategory> ruleCategoryList;
        if (-1 != parentId) {
            LambdaQueryWrapper<DataMetricRuleCategory> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(DataMetricRuleCategory::getCode);
            queryWrapper.eq(DataMetricRuleCategory::getParentId, parentId);
            ruleCategoryList = super.list(queryWrapper);
        } else {
            LambdaQueryWrapper<DataMetricRuleCategory> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(DataMetricRuleCategory::getCode);
            queryWrapper.isNull(DataMetricRuleCategory::getParentId);
            ruleCategoryList = super.list(queryWrapper);
        }

        List<DataMetricRuleCategoryVO> ruleCategoryVOList = new ArrayList<>();
        for (int i = 0; i < ruleCategoryList.size(); i++) {
            DataMetricRuleCategory ruleCategory = ruleCategoryList.get(i);
            DataMetricRuleCategoryVO ruleCategoryVO = new DataMetricRuleCategoryVO();
            BeanUtil.copyProperties(ruleCategory, ruleCategoryVO, new CopyOptions().setIgnoreNullValue(true));
            ruleCategoryVO.setHasChildren(this.isHaveChildren(ruleCategory.getId()));
            ruleCategoryVOList.add(ruleCategoryVO);
        }
        return ruleCategoryVOList;
    }

    @Override
    public IPage<DataMetricRuleCategory> page(EgdUser egdUser, Page<DataMetricRuleCategory> page, Long id) {
        LambdaQueryWrapper<DataMetricRuleCategory> queryWrapper;
        if (-1 != id) {
            queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(DataMetricRuleCategory::getCode);
            queryWrapper.eq(DataMetricRuleCategory::getParentId, id);
        } else {
            queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(DataMetricRuleCategory::getCode);
            queryWrapper.isNull(DataMetricRuleCategory::getParentId);
        }
        return this.baseMapper.selectPage(page, queryWrapper);
    }

    private Boolean isHaveChildren(Long id) {
        LambdaQueryWrapper<DataMetricRuleCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DataMetricRuleCategory::getParentId, id);
        return super.count(queryWrapper) > 0;
    }
}
