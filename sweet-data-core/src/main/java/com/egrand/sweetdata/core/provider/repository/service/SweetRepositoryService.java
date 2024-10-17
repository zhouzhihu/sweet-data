package com.egrand.sweetdata.core.provider.repository.service;

import com.egrand.sweetdata.core.provider.repository.entity.SweetRepository;
import com.egrand.sweetdata.core.provider.repository.vo.RepositoryVO;
import com.egrand.sweetdata.core.web.EgdUser;

import java.util.List;

public interface SweetRepositoryService {

    /**
     * 根据ID获取资源信息
     * @param id 资源ID
     * @return
     */
    SweetRepository loadRepositoryById(String id);

    /**
     * 查询所有资源库信息ID集合
     * @return
     */
    List<String> listIds();

    /**
     * 获取项目资源库信息
     * @param egdUser 当前用户
     * @param projectId 项目ID
     * @return 资源库列表
     */
    List<RepositoryVO> getProjectRepository(EgdUser egdUser, String projectId);
}
