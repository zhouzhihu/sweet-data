package com.egrand.sweetdata.core.repository.service;

import com.egrand.sweetdata.core.repository.entity.SweetRepository;

public interface SweetRepositoryService {

    /**
     * 根据ID获取资源信息
     * @param id 资源ID
     * @return
     */
    SweetRepository loadById(String id);
}
