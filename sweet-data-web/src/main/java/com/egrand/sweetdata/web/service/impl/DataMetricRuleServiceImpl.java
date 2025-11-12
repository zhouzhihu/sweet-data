package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.DataMetricRuleMapper;
import com.egrand.sweetdata.web.model.dto.DataMetricRuleSaveDTO;
import com.egrand.sweetdata.web.model.dto.DataMetricRuleUpdateDTO;
import com.egrand.sweetdata.web.model.entity.DataMetricRule;
import com.egrand.sweetdata.web.service.DataMetricRuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;


/**
 * 规则Service实现
 */
@Service
@Slf4j
public class DataMetricRuleServiceImpl extends ServiceImpl<DataMetricRuleMapper, DataMetricRule> implements DataMetricRuleService {
    @Override
    public DataMetricRule save(EgdUser egdUser, DataMetricRuleSaveDTO dataMetricRuleSaveDTO) {
        DataMetricRule dataMetricRule = BeanUtil.toBean(dataMetricRuleSaveDTO, DataMetricRule.class);
        dataMetricRule.setAddTime(new Date());
        dataMetricRule.setAddUser(egdUser.getId());
        dataMetricRule.setAddUserName(egdUser.getNickname());
        dataMetricRule.setEditTime(new Date());
        dataMetricRule.setEditUser(egdUser.getId());
        dataMetricRule.setEditUserName(egdUser.getNickname());
        super.save(dataMetricRule);
        return dataMetricRule;
    }

    @Override
    public Boolean update(EgdUser egdUser, Long id, DataMetricRuleUpdateDTO dataMetricRuleUpdateDTO) {
        DataMetricRule dataMetricRule = super.getById(id);
        if (dataMetricRule == null) {
            throw new SweetMessageException("指标模型规则库不存在");
        }
        dataMetricRule.setEditTime(new Date());
        dataMetricRule.setEditUser(egdUser.getId());
        dataMetricRule.setEditUserName(egdUser.getNickname());
        BeanUtil.copyProperties(dataMetricRuleUpdateDTO, dataMetricRule, new CopyOptions().setIgnoreNullValue(true));
        super.updateById(dataMetricRule);
        return true;
    }

    @Override
    public Boolean delete(EgdUser egdUser, List<Long> ids) {
        if (null == ids || ids.size() == 0)
            return true;
        ids.forEach(id -> super.getById(id));
        return super.removeByIds(ids);
    }

    @Override
    public List<DataMetricRule> list(EgdUser egdUser) {
        return super.list();
    }

    @Override
    public IPage<DataMetricRule> page(EgdUser egdUser, Page<DataMetricRule> page, Long categoryId) {
        LambdaQueryWrapper<DataMetricRule> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(DataMetricRule::getRuleCategoryId);
        if (null != categoryId)
            queryWrapper.eq(DataMetricRule::getRuleCategoryId, categoryId);
        return this.baseMapper.selectPage(page, queryWrapper);
    }
}
