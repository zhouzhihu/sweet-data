package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.RuleSaveDTO;
import com.egrand.sweetdata.web.model.dto.RuleUpdateDTO;
import com.egrand.sweetdata.web.model.entity.Rule;
import com.egrand.sweetdata.web.model.vo.RuleVO;

import java.util.List;

/**
 * 规则Service
 */
public interface RuleService extends IService<Rule> {

    /**
     * 保存规则
     * @param egdUser 当前用户
     * @param ruleSaveDTO 规则信息
     * @return 规则
     */
    Rule save(EgdUser egdUser, RuleSaveDTO ruleSaveDTO);

    /**
     * 加载规则信息
     * @param egdUser
     * @param id
     * @return
     */
    RuleVO getById(EgdUser egdUser, String id);

    /**
     * 更新规则
     * @param egdUser 当前用户
     * @param id 更新实体ID
     * @param ruleUpdateDTO 规则信息
     * @return 是否更新成功
     */
    Boolean update(EgdUser egdUser, String id, RuleUpdateDTO ruleUpdateDTO);

    /**
     * 删除规则
     * @param egdUser 当前用户
     * @param ids 规则ID集合
     * @return 是否成功
     */
    Boolean delete(EgdUser egdUser, List<String> ids);

    /**
     * 获取所有规则
     * @param egdUser 当前用户
     * @return 列表
     */
    List<Rule> list(EgdUser egdUser);

    /**
     * 根据规则类型获取所有规则
     * @param egdUser 当前用户
     * @param categoryIdList 规则类型集合
     * @param ruleType 规则类型
     * @return 规则集合
     */
    List<RuleVO> listByCategoryId(EgdUser egdUser, List<String> categoryIdList, String ruleType);

    /**
     * 获取规则分页信息
     * @param egdUser 当前用户
     * @param page 分页信息
     * @param categoryId 分类id
     * @return 分页信息
     */
    IPage<Rule> page(EgdUser egdUser, Page<Rule> page, String categoryId);
}
