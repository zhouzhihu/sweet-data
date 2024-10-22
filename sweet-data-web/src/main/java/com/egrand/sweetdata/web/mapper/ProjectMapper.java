package com.egrand.sweetdata.web.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.egrand.sweetdata.web.model.entity.Project;
import com.egrand.sweetdata.web.model.vo.ProjectDatabaseVO;
import java.util.List;

public interface ProjectMapper extends BaseMapper<Project> {
    /**
     * 获取项目关联数据源信息
     * @param id 项目ID
     * @return
     */
    List<ProjectDatabaseVO> listDatabase(String id);
}
