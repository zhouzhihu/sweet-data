package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.ProjectUpdateDTO;
import com.egrand.sweetdata.web.model.entity.Project;
import com.egrand.sweetdata.web.model.dto.ProjectSaveDTO;
import com.egrand.sweetdata.web.model.vo.ProjectDatabaseVO;

import java.util.List;

/**
 * 项目Service接口
 */
public interface ProjectService extends IService<Project> {
    /**
     * 保存项目
     * @param egdUser 当前用户
     * @param projectSaveDTO 项目信息
     * @return 项目
     */
    Project save(EgdUser egdUser, ProjectSaveDTO projectSaveDTO);

    /**
     * 更新项目
     * @param egdUser 当前用户
     * @param id 更新实体ID
     * @param projectUpdateDTO 项目信息
     * @return 是否更新成功
     */
    Boolean update(EgdUser egdUser, String id, ProjectUpdateDTO projectUpdateDTO);

    /**
     * 删除项目
     * @param egdUser 当前用户
     * @param ids 项目ID集合
     * @return 是否成功
     */
    Boolean delete(EgdUser egdUser, List<String> ids);

    /**
     * 获取所有项目
     * @param egdUser 当前用户
     * @return 项目列表
     */
    List<Project> list(EgdUser egdUser);

    /**
     * 获取项目关联数据源信息
     * @param egdUser 当前用户
     * @param id 项目ID
     * @return 项目关联数据源信息列表
     */
    List<ProjectDatabaseVO> listDatabase(EgdUser egdUser, String id);
}
