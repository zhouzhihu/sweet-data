package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.ProjectCategorySaveDTO;
import com.egrand.sweetdata.web.model.dto.ProjectCategoryUpdateDTO;
import com.egrand.sweetdata.web.model.entity.ProjectCategory;
import com.egrand.sweetdata.web.model.vo.ProjectCategoryVO;

import java.util.List;

/**
 * 项目分类Service
 */
public interface ProjectCategoryService extends IService<ProjectCategory> {
    /**
     * 保存项目分类
     * @param egdUser 当前用户
     * @param projectCategorySaveDTO 项目分类信息
     * @return 项目
     */
    ProjectCategory save(EgdUser egdUser, ProjectCategorySaveDTO projectCategorySaveDTO);

    /**
     * 更新项目分类
     * @param egdUser 当前用户
     * @param id 更新实体ID
     * @param projectCategoryUpdateDTO 项目分类信息
     * @return 是否更新成功
     */
    Boolean update(EgdUser egdUser, String id, ProjectCategoryUpdateDTO projectCategoryUpdateDTO);

    /**
     * 删除项目分类
     * @param egdUser 当前用户
     * @param ids 项目ID集合
     * @return 是否成功
     */
    Boolean delete(EgdUser egdUser, List<String> ids);

    /**
     * 获取所有项目分类
     * @param egdUser 当前用户
     * @return 项目列表
     */
    List<ProjectCategory> list(EgdUser egdUser);

    /**
     * 获取子项目分类
     * @param egdUser 当前用户
     * @param parentId 父项目分类ID
     * @return 子项目分类
     */
    List<ProjectCategoryVO> listChildren(EgdUser egdUser, String parentId);

    /**
     * 根据项目ID获取第一层项目分类
     * @param egdUser 当前用户
     * @param projectId 项目ID
     * @return 项目分类ID
     */
    List<ProjectCategoryVO> listFirstLevelByProject(EgdUser egdUser, String projectId);

    /**
     * 根据项目ID获取第一层项目分类分页
     * @param egdUser 当前用户
     * @param projectId 项目ID
     * @return 项目分类ID
     */
    IPage<ProjectCategory> listFirstLevelPageByProject(EgdUser egdUser, Page<ProjectCategory> page, String projectId);

    /**
     * 获取项目分类分页信息
     * @param egdUser 当前用户
     * @param page 分页信息
     * @param id 项目分类id
     * @return 分页信息
     */
    IPage<ProjectCategory> page(EgdUser egdUser, Page<ProjectCategory> page, String id);
}
