package com.egrand.sweetdata.core.repository.service;

import com.egrand.sweetdata.core.repository.entity.SweetRepository;

import java.util.List;

public interface SweetRepositoryService {

    /**
     * 根据ID获取资源信息
     * @param id 资源ID
     * @return
     */
    SweetRepository loadById(String id);

    /**
     * 查询所有资源信息
     * @return
     */
    List<String> selectAllRep();
}
