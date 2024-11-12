package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.RuleCategoryMapper;
import com.egrand.sweetdata.web.model.dto.RuleCategorySaveDTO;
import com.egrand.sweetdata.web.model.dto.RuleCategoryUpdateDTO;
import com.egrand.sweetdata.web.model.entity.RuleCategory;
import com.egrand.sweetdata.web.model.vo.RuleCategoryVO;
import com.egrand.sweetdata.web.service.RuleCategoryService;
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
public class RuleCategoryServiceImpl extends ServiceImpl<RuleCategoryMapper, RuleCategory> implements RuleCategoryService {
    @Override
    public RuleCategory save(EgdUser egdUser, RuleCategorySaveDTO ruleCategorySaveDTO) {
        RuleCategory ruleCategory = BeanUtil.toBean(ruleCategorySaveDTO, RuleCategory.class);
        ruleCategory.setId(StringUtil.generateUniqueId());
        ruleCategory.setAddTime(new Date());
        ruleCategory.setAddUser(egdUser.getId());
        ruleCategory.setAddUserName(egdUser.getNickname());
        ruleCategory.setEditTime(new Date());
        ruleCategory.setEditUser(egdUser.getId());
        ruleCategory.setEditUserName(egdUser.getNickname());
        super.save(ruleCategory);
        return ruleCategory;
    }

    @Override
    public Boolean update(EgdUser egdUser, String id, RuleCategoryUpdateDTO ruleCategoryUpdateDTO) {
        RuleCategory ruleCategory = super.getById(id);
        if (ruleCategory == null) {
            throw new SweetMessageException("分类不存在");
        }
        ruleCategory.setEditTime(new Date());
        ruleCategory.setEditUser(egdUser.getId());
        ruleCategory.setEditUserName(egdUser.getNickname());
        BeanUtil.copyProperties(ruleCategoryUpdateDTO, ruleCategory, new CopyOptions().setIgnoreNullValue(true));
        return super.updateById(ruleCategory);
    }

    @Override
    public Boolean delete(EgdUser egdUser, List<String> ids) {
        if (null == ids || ids.size() == 0)
            return true;
        ids.forEach(id -> {
            RuleCategory ruleCategory = super.getById(id);
            if (null != ruleCategory && this.isHaveChildren(ruleCategory.getId()))
                throw new SweetMessageException("分类存在子分类，不能删除");
        });
        return super.removeByIds(ids);
    }

    @Override
    public List<RuleCategory> list(EgdUser egdUser) {
        return super.list();
    }

    @Override
    public List<RuleCategoryVO> listChildren(EgdUser egdUser, String parentId) {
        List<RuleCategory> ruleCategoryList;
        if (!"-1".equals(parentId)) {
            LambdaQueryWrapper<RuleCategory> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(RuleCategory::getCode);
            queryWrapper.eq(RuleCategory::getParentId, parentId);
            ruleCategoryList = super.list(queryWrapper);
        } else {
            LambdaQueryWrapper<RuleCategory> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(RuleCategory::getCode);
            queryWrapper.isNull(RuleCategory::getParentId);
            ruleCategoryList = super.list(queryWrapper);
        }

        List<RuleCategoryVO> ruleCategoryVOList = new ArrayList<>();
        for (int i = 0; i < ruleCategoryList.size(); i++) {
            RuleCategory ruleCategory = ruleCategoryList.get(i);
            RuleCategoryVO ruleCategoryVO = new RuleCategoryVO();
            BeanUtil.copyProperties(ruleCategory, ruleCategoryVO, new CopyOptions().setIgnoreNullValue(true));
            ruleCategoryVO.setHasChildren(this.isHaveChildren(ruleCategory.getId()));
            ruleCategoryVOList.add(ruleCategoryVO);
        }
        return ruleCategoryVOList;
    }

    @Override
    public IPage<RuleCategory> page(EgdUser egdUser, Page<RuleCategory> page, String id) {
        LambdaQueryWrapper<RuleCategory> queryWrapper;
        if (!"-1".equals(id)) {
            queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(RuleCategory::getCode);
            queryWrapper.eq(RuleCategory::getParentId, id);
        } else {
            queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(RuleCategory::getCode);
            queryWrapper.isNull(RuleCategory::getParentId);
        }
        return this.baseMapper.selectPage(page, queryWrapper);
    }

    private Boolean isHaveChildren(String id) {
        LambdaQueryWrapper<RuleCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RuleCategory::getParentId, id);
        return super.count(queryWrapper) > 0;
    }
}
