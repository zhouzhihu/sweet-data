package com.egrand.sweetdata.core.provider.repository.service;

import com.egrand.sweetdata.core.provider.repository.entity.SweetRepository;

import java.util.List;

/**
 * Sweet Data提供资源库接口，提供给第三方资源库实现的依赖接口，
 * 第三方资源库可以调用接口获得Sweet Data提供的资源库存储数据
 */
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
