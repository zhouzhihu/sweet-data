package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.web.mapper.ProjectDatabaseMapper;
import com.egrand.sweetdata.web.mapper.ProjectMapper;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.ProjectUpdateDTO;
import com.egrand.sweetdata.web.model.entity.Project;
import com.egrand.sweetdata.web.model.dto.ProjectSaveDTO;
import com.egrand.sweetdata.web.model.entity.ProjectDatabase;
import com.egrand.sweetdata.web.model.vo.ProjectDatabaseVO;
import com.egrand.sweetdata.web.service.ProjectService;
import com.egrand.sweetdata.web.service.RepositoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private ProjectDatabaseMapper projectDatabaseMapper;

    @Autowired
    private RepositoryService repositoryService;

    @Override
    @Transactional
    public Project save(EgdUser egdUser, ProjectSaveDTO projectSaveDTO) {
        Project project = BeanUtil.toBean(projectSaveDTO, Project.class);
        project.setAddTime(new Date());
        project.setAddUser(egdUser.getId());
        project.setAddUserName(egdUser.getNickname());
        project.setEditTime(new Date());
        project.setEditUser(egdUser.getId());
        project.setEditUserName(egdUser.getNickname());
        super.save(project);
        // 构建文件资源库
        try {
            this.repositoryService.createProjectRepository(egdUser, project.getId(), project.getName());
        } catch (Exception e) {
            throw new SweetMessageException("资源库创建失败，请检查资源库文件路径配置是否正确！");
        }
        return project;
    }

    @Override
    public Boolean update(EgdUser egdUser, Long id, ProjectUpdateDTO projectUpdateDTO) {
        Project project = super.getById(id);
        if (project == null) {
            throw new SweetMessageException("当前项目不存在");
        }
        project.setEditTime(new Date());
        project.setEditUser(egdUser.getId());
        project.setEditUserName(egdUser.getNickname());
        BeanUtil.copyProperties(projectUpdateDTO, project, new CopyOptions().setIgnoreNullValue(true));
        return super.updateById(project);
    }

    @Override
    public Boolean delete(EgdUser egdUser, List<Long> ids) {
        return super.removeByIds(ids);
    }

    @Override
    public List<Project> list(EgdUser egdUser) {
        return super.list();
    }

    @Override
    public Boolean addDatabase(EgdUser egdUser, Long id, String databaseId) {
        ProjectDatabase projectDatabase = new ProjectDatabase();
        projectDatabase.setProjectId(id);
        projectDatabase.setDatabaseId(databaseId);
        return this.projectDatabaseMapper.insert(projectDatabase) > 0;
    }

    @Override
    public Boolean removeDatabase(EgdUser egdUser, Long id, String databaseId) {
        LambdaQueryWrapper<ProjectDatabase> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ProjectDatabase::getProjectId, id);
        queryWrapper.eq(ProjectDatabase::getDatabaseId, databaseId);
        return this.projectDatabaseMapper.delete(queryWrapper) > 0;
    }

    @Override
    public List<ProjectDatabaseVO> listDatabase(EgdUser egdUser, Long id) {
        return this.projectMapper.listDatabase(id);
    }
}
