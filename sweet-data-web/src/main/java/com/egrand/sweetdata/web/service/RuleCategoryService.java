package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.RuleCategorySaveDTO;
import com.egrand.sweetdata.web.model.dto.RuleCategoryUpdateDTO;
import com.egrand.sweetdata.web.model.entity.RuleCategory;
import com.egrand.sweetdata.web.model.vo.RuleCategoryVO;

import java.util.List;

/**
 * 规则分类Service
 */
public interface RuleCategoryService extends IService<RuleCategory> {
    /**
     * 保存分类
     * @param egdUser 当前用户
     * @param ruleCategorySaveDTO 分类信息
     * @return 分类
     */
    RuleCategory save(EgdUser egdUser, RuleCategorySaveDTO ruleCategorySaveDTO);

    /**
     * 更新分类
     * @param egdUser 当前用户
     * @param id 更新实体ID
     * @param ruleCategoryUpdateDTO 分类信息
     * @return 是否更新成功
     */
    Boolean update(EgdUser egdUser, String id, RuleCategoryUpdateDTO ruleCategoryUpdateDTO);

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
    List<RuleCategory> list(EgdUser egdUser);

    /**
     * 获取子分类
     * @param egdUser 当前用户
     * @param parentId 父分类ID
     * @return 子分类
     */
    List<RuleCategoryVO> listChildren(EgdUser egdUser, String parentId);

    /**
     * 获取分类分页信息
     * @param egdUser 当前用户
     * @param page 分页信息
     * @param id 分类id
     * @return 分页信息
     */
    IPage<RuleCategory> page(EgdUser egdUser, Page<RuleCategory> page, String id);
}
