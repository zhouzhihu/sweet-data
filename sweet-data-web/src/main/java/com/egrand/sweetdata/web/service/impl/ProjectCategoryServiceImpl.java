package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ProjectCategoryMapper;
import com.egrand.sweetdata.web.model.dto.ProjectCategorySaveDTO;
import com.egrand.sweetdata.web.model.dto.ProjectCategoryUpdateDTO;
import com.egrand.sweetdata.web.model.entity.ProjectCategory;
import com.egrand.sweetdata.web.model.vo.ProjectCategoryVO;
import com.egrand.sweetdata.web.service.ProjectCategoryService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ProjectCategoryServiceImpl extends ServiceImpl<ProjectCategoryMapper, ProjectCategory> implements ProjectCategoryService {

    @Override
    public ProjectCategory save(EgdUser egdUser, ProjectCategorySaveDTO projectCategorySaveDTO) {
        ProjectCategory projectCategory = BeanUtil.toBean(projectCategorySaveDTO, ProjectCategory.class);
        projectCategory.setId(StringUtil.generateUniqueId());
        projectCategory.setAddTime(new Date());
        projectCategory.setAddUser(egdUser.getId());
        projectCategory.setEditTime(new Date());
        projectCategory.setEditUser(egdUser.getId());
        super.save(projectCategory);
        return projectCategory;
    }

    @Override
    public Boolean update(EgdUser egdUser, String id, ProjectCategoryUpdateDTO projectCategoryUpdateDTO) {
        ProjectCategory projectCategory = super.getById(id);
        if (projectCategory == null) {
            throw new SweetMessageException("项目分类不存在");
        }
        projectCategory.setEditTime(new Date());
        projectCategory.setEditUser(egdUser.getId());
        BeanUtil.copyProperties(projectCategoryUpdateDTO, projectCategory, new CopyOptions().setIgnoreNullValue(true));
        return super.updateById(projectCategory);
    }

    @Override
    public Boolean delete(EgdUser egdUser, List<String> ids) {
        if (null == ids || ids.size() == 0)
            return true;
        ids.forEach(id -> {
            ProjectCategory projectCategory = super.getById(id);
            if (null != projectCategory && this.isHaveChildren(projectCategory.getId()))
                throw new SweetMessageException("项目分类存在子分类，不能删除");
        });
        return super.removeByIds(ids);
    }

    @Override
    public List<ProjectCategory> list(EgdUser egdUser) {
        return super.list();
    }

    @Override
    public List<ProjectCategoryVO> listChildren(EgdUser egdUser, String parentId) {
        List<ProjectCategory> projectCategoryList;
        if (!"-1".equals(parentId)) {
            LambdaQueryWrapper<ProjectCategory> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(ProjectCategory::getOrderNo);
            queryWrapper.eq(ProjectCategory::getParentId, parentId);
            projectCategoryList = super.list(queryWrapper);
        } else {
            LambdaQueryWrapper<ProjectCategory> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(ProjectCategory::getOrderNo);
            queryWrapper.isNull(ProjectCategory::getParentId);
            projectCategoryList = super.list(queryWrapper);
        }

        List<ProjectCategoryVO> projectCategoryVOList = new ArrayList<>();
        for (int i = 0; i < projectCategoryList.size(); i++) {
            ProjectCategory projectCategory = projectCategoryList.get(i);
            ProjectCategoryVO projectCategoryVO = new ProjectCategoryVO();
            BeanUtil.copyProperties(projectCategory, projectCategoryVO, new CopyOptions().setIgnoreNullValue(true));
            projectCategoryVO.setHasChildren(this.isHaveChildren(projectCategory.getId()));
            projectCategoryVOList.add(projectCategoryVO);
        }
        return projectCategoryVOList;
    }

    @Override
    public List<ProjectCategoryVO> listFirstLevelByProject(EgdUser egdUser, String projectId) {
        LambdaQueryWrapper<ProjectCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(ProjectCategory::getOrderNo);
        queryWrapper.eq(ProjectCategory::getProjectId, projectId);
        queryWrapper.isNull(ProjectCategory::getParentId);
        List<ProjectCategory> projectCategoryList = super.list(queryWrapper);
        List<ProjectCategoryVO> projectCategoryVOList = new ArrayList<>();
        for (int i = 0; i < projectCategoryList.size(); i++) {
            ProjectCategory projectCategory = projectCategoryList.get(i);
            ProjectCategoryVO projectCategoryVO = new ProjectCategoryVO();
            BeanUtil.copyProperties(projectCategory, projectCategoryVO, new CopyOptions().setIgnoreNullValue(true));
            projectCategoryVO.setHasChildren(this.isHaveChildren(projectCategory.getId()));
            projectCategoryVOList.add(projectCategoryVO);
        }
        return projectCategoryVOList;
    }

    @Override
    public IPage<ProjectCategory> listFirstLevelPageByProject(EgdUser egdUser, Page<ProjectCategory> page, String projectId) {
        LambdaQueryWrapper<ProjectCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(ProjectCategory::getOrderNo);
        queryWrapper.eq(ProjectCategory::getProjectId, projectId);
        queryWrapper.isNull(ProjectCategory::getParentId);
        return this.baseMapper.selectPage(page, queryWrapper);
    }

    @Override
    public IPage<ProjectCategory> page(EgdUser egdUser, Page<ProjectCategory> page, String id) {
        LambdaQueryWrapper<ProjectCategory> queryWrapper;
        if (!"-1".equals(id)) {
            queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(ProjectCategory::getOrderNo);
            queryWrapper.eq(ProjectCategory::getParentId, id);
        } else {
            queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByAsc(ProjectCategory::getOrderNo);
            queryWrapper.isNull(ProjectCategory::getParentId);
        }
        return this.baseMapper.selectPage(page, queryWrapper);
    }

    private Boolean isHaveChildren(String id) {
        LambdaQueryWrapper<ProjectCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ProjectCategory::getParentId, id);
        return super.count(queryWrapper) > 0;
    }
}
