package com.egrand.sweetdata.core.provider.repository.service;

import com.egrand.sweetdata.core.provider.repository.entity.SweetRepository;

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
}
