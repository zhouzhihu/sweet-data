package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.web.mapper.ProjectMapper;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.ProjectUpdateDTO;
import com.egrand.sweetdata.web.model.entity.Project;
import com.egrand.sweetdata.web.model.dto.ProjectSaveDTO;
import com.egrand.sweetdata.web.model.vo.ProjectDatabaseVO;
import com.egrand.sweetdata.web.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;

@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

    @Autowired
    private ProjectMapper projectMapper;

    @Override
    public Project save(EgdUser egdUser, ProjectSaveDTO projectSaveDTO) {
        Project project = BeanUtil.toBean(projectSaveDTO, Project.class);
        project.setId(StringUtil.generateUniqueId());
        project.setAddTime(new Date());
        project.setAddUser(egdUser.getId());
        project.setEditTime(new Date());
        project.setEditUser(egdUser.getId());
        super.save(project);
        return project;
    }

    @Override
    public Boolean update(EgdUser egdUser, String id, ProjectUpdateDTO projectUpdateDTO) {
        Project project = super.getById(id);
        if (project == null) {
            throw new SweetMessageException("当前项目不存在");
        }
        project.setEditTime(new Date());
        project.setEditUser(egdUser.getId());
        BeanUtil.copyProperties(projectUpdateDTO, project, new CopyOptions().setIgnoreNullValue(true));
        return super.updateById(project);
    }

    @Override
    public Boolean delete(EgdUser egdUser, List<String> ids) {
        return super.removeByIds(ids);
    }

    @Override
    public List<Project> list(EgdUser egdUser) {
        return super.list();
    }

    @Override
    public List<ProjectDatabaseVO> listDatabase(EgdUser egdUser, String id) {
        return this.projectMapper.listDatabase(id);
    }
}
