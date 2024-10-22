package com.egrand.sweetdata.web.service;

import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.ProjectUpdateDTO;
import com.egrand.sweetdata.web.model.entity.Project;
import com.egrand.sweetdata.web.model.dto.ProjectSaveDTO;

/**
 * 项目Service接口
 */
public interface ProjectService {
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
}
