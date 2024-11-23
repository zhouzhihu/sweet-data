package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.ProjectApiCategorySaveDTO;
import com.egrand.sweetdata.web.model.dto.ProjectApiCategoryUpdateDTO;
import com.egrand.sweetdata.web.model.entity.ProjectApiCategory;
import com.egrand.sweetdata.web.model.vo.ProjectApiCategoryVO;

import java.util.List;

/**
 * 项目API分类Service
 */
public interface ProjectApiCategoryService extends IService<ProjectApiCategory> {
    /**
     * 保存项目API分类
     * @param egdUser 当前用户
     * @param projectApiCategorySaveDTO 项目API分类保存信息
     * @return 项目分类信息
     */
    ProjectApiCategoryVO save(EgdUser egdUser, ProjectApiCategorySaveDTO projectApiCategorySaveDTO);

    /**
     * 更新项目API分类
     * @param egdUser 当前用户
     * @param apiId API ID
     * @param projectApiCategoryUpdateDTO 项目API分类更新信息
     * @return 是否成功
     */
    Boolean update(EgdUser egdUser, Long apiId, ProjectApiCategoryUpdateDTO projectApiCategoryUpdateDTO);

    /**
     * 删除项目API分类
     * @param egdUser 当前用户
     * @param apiIdList API ID列表
     * @return 是否成功
     */
    Boolean delete(EgdUser egdUser, List<Long> apiIdList);

    /**
     * 加载项目第一层子分类
     * @param egdUser 当前用户
     * @param projectId 项目ID
     * @return 项目API分类信息
     */
    List<ProjectApiCategoryVO> listChildren(EgdUser egdUser, String projectId);
}
