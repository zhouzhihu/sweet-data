package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.RuleMapper;
import com.egrand.sweetdata.web.model.dto.RuleSaveDTO;
import com.egrand.sweetdata.web.model.dto.RuleUpdateDTO;
import com.egrand.sweetdata.web.model.entity.Rule;
import com.egrand.sweetdata.web.service.RuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 规则Service实现
 */
@Service
@Slf4j
public class RuleServiceImpl extends ServiceImpl<RuleMapper, Rule> implements RuleService {
    @Override
    public Rule save(EgdUser egdUser, RuleSaveDTO ruleSaveDTO) {
        Rule rule = BeanUtil.toBean(ruleSaveDTO, Rule.class);
        rule.setId(StringUtil.generateUniqueId());
        rule.setAddTime(new Date());
        rule.setAddUser(egdUser.getId());
        rule.setAddUserName(egdUser.getNickname());
        rule.setEditTime(new Date());
        rule.setEditUser(egdUser.getId());
        rule.setEditUserName(egdUser.getNickname());
        super.save(rule);
        return rule;
    }

    @Override
    public Boolean update(EgdUser egdUser, String id, RuleUpdateDTO ruleUpdateDTO) {
        Rule rule = super.getById(id);
        if (rule == null) {
            throw new SweetMessageException("规则不存在");
        }
        rule.setEditTime(new Date());
        rule.setEditUser(egdUser.getId());
        rule.setEditUserName(egdUser.getNickname());
        BeanUtil.copyProperties(ruleUpdateDTO, rule, new CopyOptions().setIgnoreNullValue(true));
        return super.updateById(rule);
    }

    @Override
    public Boolean delete(EgdUser egdUser, List<String> ids) {
        if (null == ids || ids.size() == 0)
            return true;
        ids.forEach(id -> super.getById(id));
        return super.removeByIds(ids);
    }

    @Override
    public List<Rule> list(EgdUser egdUser) {
        return super.list();
    }

    @Override
    public IPage<Rule> page(EgdUser egdUser, Page<Rule> page, String categoryId) {
        LambdaQueryWrapper<Rule> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(Rule::getRuleCategoryId);
        if (StrUtil.isNotEmpty(categoryId))
            queryWrapper.eq(Rule::getRuleCategoryId, categoryId);
        return this.baseMapper.selectPage(page, queryWrapper);
    }
}
