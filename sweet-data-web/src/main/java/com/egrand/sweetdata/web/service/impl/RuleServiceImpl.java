package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.RuleMapper;
import com.egrand.sweetdata.web.model.dto.RuleParameterSaveDTO;
import com.egrand.sweetdata.web.model.dto.RuleParameterUpdateDTO;
import com.egrand.sweetdata.web.model.dto.RuleSaveDTO;
import com.egrand.sweetdata.web.model.dto.RuleUpdateDTO;
import com.egrand.sweetdata.web.model.entity.Rule;
import com.egrand.sweetdata.web.model.entity.RuleParameter;
import com.egrand.sweetdata.web.model.vo.RuleVO;
import com.egrand.sweetdata.web.service.RuleParameterService;
import com.egrand.sweetdata.web.service.RuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 规则Service实现
 */
@Service
@Slf4j
public class RuleServiceImpl extends ServiceImpl<RuleMapper, Rule> implements RuleService {

    @Autowired
    private RuleParameterService ruleParameterService;

    @Override
    @Transactional
    public Rule save(EgdUser egdUser, RuleSaveDTO ruleSaveDTO) {
        Rule rule = BeanUtil.toBean(ruleSaveDTO, Rule.class);
        String ruleId = StringUtil.generateUniqueId();
        rule.setId(ruleId);
        rule.setAddTime(new Date());
        rule.setAddUser(egdUser.getId());
        rule.setAddUserName(egdUser.getNickname());
        rule.setEditTime(new Date());
        rule.setEditUser(egdUser.getId());
        rule.setEditUserName(egdUser.getNickname());
        super.save(rule);
        List<RuleParameterSaveDTO> ruleParameterSaveDTOList = ruleSaveDTO.getRuleParameterSaveDTOList();
        if (null != ruleParameterSaveDTOList && ruleParameterSaveDTOList.size() != 0) {
            List<RuleParameter> ruleParameterList = new ArrayList<>();
            ruleParameterSaveDTOList.forEach(ruleParameterSaveDTO -> {
                RuleParameter ruleParameter = new RuleParameter();
                ruleParameter.setId(StringUtil.generateUniqueId());
                ruleParameter.setRuleId(ruleId);
                BeanUtil.copyProperties(ruleParameterSaveDTO, ruleParameter, new CopyOptions().setIgnoreNullValue(true));
                ruleParameterList.add(ruleParameter);
            });
            this.ruleParameterService.saveBatch(ruleParameterList);
        }
        return rule;
    }

    @Override
    public RuleVO getById(EgdUser egdUser, String id) {
        Rule rule = super.getById(id);
        if (rule == null) {
            throw new SweetMessageException("规则不存在");
        }
        RuleVO ruleVO = new RuleVO();
        ruleVO.setRuleId(rule.getId());
        BeanUtil.copyProperties(rule, ruleVO, new CopyOptions().setIgnoreNullValue(true));
        // 加载规则参数
        List<RuleParameter> ruleParameterList = this.ruleParameterService.listByRuleId(rule.getId());
        if (null != ruleParameterList && ruleParameterList.size() != 0) {
            List<RuleParameterUpdateDTO> ruleParameterUpdateDTOList = new ArrayList<>();
            ruleParameterList.forEach(ruleParameter -> {
                RuleParameterUpdateDTO ruleParameterUpdateDTO = new RuleParameterUpdateDTO();
                BeanUtil.copyProperties(ruleParameter, ruleParameterUpdateDTO, new CopyOptions().setIgnoreNullValue(true));
                ruleParameterUpdateDTOList.add(ruleParameterUpdateDTO);
            });
            ruleVO.setRuleParameterUpdateDTOList(ruleParameterUpdateDTOList);
        }
        return ruleVO;
    }

    @Override
    @Transactional
    public Boolean update(EgdUser egdUser, String id, RuleUpdateDTO ruleUpdateDTO) {
        Rule rule = super.getById(id);
        if (rule == null) {
            throw new SweetMessageException("规则不存在");
        }
        rule.setEditTime(new Date());
        rule.setEditUser(egdUser.getId());
        rule.setEditUserName(egdUser.getNickname());
        BeanUtil.copyProperties(ruleUpdateDTO, rule, new CopyOptions().setIgnoreNullValue(true));
        super.updateById(rule);
        List<RuleParameterUpdateDTO> ruleParameterUpdateDTOList = ruleUpdateDTO.getRuleParameterUpdateDTOList();
        if (null == ruleParameterUpdateDTOList || ruleParameterUpdateDTOList.size() == 0) {
            this.ruleParameterService.deleteByRuleId(rule.getId());
            return true;
        }
        // 计算需要删除数据模型结构
        List<String> delRuleParameterIdList = new ArrayList<>();
        List<RuleParameter> ruleParameterList = this.ruleParameterService.listByRuleId(rule.getId());
        if (null != ruleParameterList && ruleParameterList.size() != 0) {
            ruleParameterList.forEach(ruleParameter -> {
                boolean isHave = false;
                for (int i = 0; i < ruleParameterUpdateDTOList.size(); i++) {
                    RuleParameterUpdateDTO ruleParameterUpdateDTO = ruleParameterUpdateDTOList.get(i);
                    if (ruleParameter.getId().equals(ruleParameterUpdateDTO.getId()))
                        isHave = true;
                }
                if (!isHave) {
                    delRuleParameterIdList.add(ruleParameter.getId());
                }
            });
            this.ruleParameterService.removeByIds(delRuleParameterIdList);
        }
        // 计算需要更新和增加的数据模型结构
        List<RuleParameter> addRuleParameterList = new ArrayList<>();
        ruleParameterUpdateDTOList.forEach(ruleParameterUpdateDTO -> {
            if (StrUtil.isNotEmpty(ruleParameterUpdateDTO.getId())) {
                // 存在则更新规则参数
                RuleParameter ruleParameter = this.ruleParameterService.getById(ruleParameterUpdateDTO.getId());
                if (null != ruleParameter) {
                    BeanUtil.copyProperties(ruleParameterUpdateDTO, ruleParameter, new CopyOptions().setIgnoreNullValue(true));
                    this.ruleParameterService.updateById(ruleParameter);
                }
            } else {
                // 不存在则增加规则参数
                RuleParameter ruleParameter = BeanUtil.toBean(ruleParameterUpdateDTO, RuleParameter.class);
                ruleParameter.setId(StringUtil.generateUniqueId());
                ruleParameter.setRuleId(id);
                addRuleParameterList.add(ruleParameter);
            }
        });
        this.ruleParameterService.saveBatch(addRuleParameterList);
        return true;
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
    public List<RuleVO> listByCategoryId(EgdUser egdUser, List<String> categoryIdList, String ruleType) {
        QueryWrapper<Rule> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("rule_type", ruleType);
        queryWrapper.in("rule_category_id", categoryIdList);
        List<Rule> ruleList = this.list(queryWrapper);
        if (null == ruleList || ruleList.size() == 0)
            return null;
        List<RuleVO> ruleVOList = new ArrayList<>();
        for (Rule rule : ruleList) {
            RuleVO ruleVO = new RuleVO();
            ruleVO.setRuleId(rule.getId());
            BeanUtil.copyProperties(rule, ruleVO, new CopyOptions().setIgnoreNullValue(true));
            // 加载规则参数
            List<RuleParameter> ruleParameterList = this.ruleParameterService.listByRuleId(rule.getId());
            if (null != ruleParameterList && ruleParameterList.size() != 0) {
                List<RuleParameterUpdateDTO> ruleParameterUpdateDTOList = new ArrayList<>();
                ruleParameterList.forEach(ruleParameter -> {
                    RuleParameterUpdateDTO ruleParameterUpdateDTO = new RuleParameterUpdateDTO();
                    BeanUtil.copyProperties(ruleParameter, ruleParameterUpdateDTO, new CopyOptions().setIgnoreNullValue(true));
                    ruleParameterUpdateDTOList.add(ruleParameterUpdateDTO);
                });
                ruleVO.setRuleParameterUpdateDTOList(ruleParameterUpdateDTOList);
            }
            ruleVOList.add(ruleVO);
        }
        return ruleVOList;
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
