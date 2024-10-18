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
import com.egrand.sweetdata.web.service.ProjectService;
import org.springframework.stereotype.Service;
import java.util.Date;

@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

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
    public Boolean update(EgdUser egdUser, ProjectUpdateDTO projectUpdateDTO) {
        Project project = super.getById(projectUpdateDTO.getId());
        project.setEditTime(new Date());
        project.setEditUser(egdUser.getId());
        if (project == null) {
            throw new SweetMessageException("当前项目不存在");
        }
        BeanUtil.copyProperties(projectUpdateDTO, project, new CopyOptions().setIgnoreNullValue(true));
        return super.updateById(project);
    }
}
