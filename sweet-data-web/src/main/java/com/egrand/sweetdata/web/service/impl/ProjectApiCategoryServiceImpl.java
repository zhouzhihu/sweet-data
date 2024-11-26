package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.api.model.dto.ApiSaveDTO;
import com.egrand.sweetdata.api.model.entity.Api;
import com.egrand.sweetdata.api.service.ApiService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ProjectApiCategoryMapper;
import com.egrand.sweetdata.web.model.dto.ProjectApiCategorySaveDTO;
import com.egrand.sweetdata.web.model.dto.ProjectApiCategoryUpdateDTO;
import com.egrand.sweetdata.web.model.entity.ProjectApiCategory;
import com.egrand.sweetdata.web.model.vo.ProjectApiCategoryVO;
import com.egrand.sweetdata.web.service.ProjectApiCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 项目API分类Service实现
 */
@Slf4j
@Service
public class ProjectApiCategoryServiceImpl extends ServiceImpl<ProjectApiCategoryMapper, ProjectApiCategory>
        implements ProjectApiCategoryService {

    @Autowired
    private ApiService apiService;

    @Override
    @Transactional
    public ProjectApiCategoryVO save(EgdUser egdUser, ProjectApiCategorySaveDTO projectApiCategorySaveDTO) {
        ProjectApiCategoryVO projectApiCategoryVO = new ProjectApiCategoryVO();
        BeanUtil.copyProperties(projectApiCategorySaveDTO, projectApiCategoryVO, new CopyOptions().setIgnoreNullValue(true));
        Api api = this.apiService.save(ApiSaveDTO.builder()
                .parentId(projectApiCategorySaveDTO.getParentId())
                .type(Api.TYPE_FOLDER)
                .name(projectApiCategorySaveDTO.getName())
                .path(projectApiCategorySaveDTO.getPath())
                .addTime(new Date())
                .addUser(egdUser.getId())
                .addUserName(egdUser.getNickname())
                .editTime(new Date())
                .editUser(egdUser.getId())
                .editUserName(egdUser.getNickname())
                .build());
        projectApiCategoryVO.setId(api.getId());
        projectApiCategoryVO.setType(Api.TYPE_FOLDER);
        // 如果是第一层目录，则建立项目与分类关联关系表
        if (null == projectApiCategorySaveDTO.getParentId()) {
            ProjectApiCategory projectApiCategory = new ProjectApiCategory();
            projectApiCategory.setApiFolderId(api.getId());
            projectApiCategory.setProjectId(projectApiCategorySaveDTO.getProjectId());
            this.save(projectApiCategory);
        }
        return projectApiCategoryVO;
    }

    @Override
    public Boolean update(EgdUser egdUser, Long apiId, ProjectApiCategoryUpdateDTO projectApiCategoryUpdateDTO) {
        this.apiService.save(ApiSaveDTO.builder()
                .id(apiId)
                .parentId(projectApiCategoryUpdateDTO.getParentId())
                .type(Api.TYPE_FOLDER)
                .name(projectApiCategoryUpdateDTO.getName())
                .path(projectApiCategoryUpdateDTO.getPath())
                .editTime(new Date())
                .editUser(egdUser.getId())
                .editUserName(egdUser.getNickname())
                .build());
        return true;
    }

    @Override
    @Transactional
    public Boolean delete(EgdUser egdUser, List<Long> apiIdList) {
        this.apiService.delete(apiIdList);
        QueryWrapper<ProjectApiCategory> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("api_folder_id", apiIdList);
        this.remove(queryWrapper);
        return true;
    }

    @Override
    public List<ProjectApiCategoryVO> listChildren(EgdUser egdUser, String projectId) {
        QueryWrapper<ProjectApiCategory> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("project_id", projectId);
        List<ProjectApiCategory> projectApiCategoryList = this.list(queryWrapper);
        if (null == projectApiCategoryList || projectApiCategoryList.size() == 0)
            return null;
        List<ProjectApiCategoryVO> projectApiCategoryVOList = new ArrayList<>();
        for (ProjectApiCategory projectApiCategory : projectApiCategoryList) {
            Api api = this.apiService.getById(projectApiCategory.getApiFolderId());
            if (null != api) {
                ProjectApiCategoryVO projectApiCategoryVO = new ProjectApiCategoryVO();
                projectApiCategoryVO.setId(api.getId());
                projectApiCategoryVO.setParentId(api.getParentId());
                projectApiCategoryVO.setProjectId(projectId);
                projectApiCategoryVO.setName(api.getName());
                projectApiCategoryVO.setPath(api.getPath());
                projectApiCategoryVO.setType(api.getType());
                projectApiCategoryVOList.add(projectApiCategoryVO);
            }
        }
        return projectApiCategoryVOList;
    }
}
