package com.egrand.sweetdata.database.service;

/**
 * 数据源资源服务接口
 */
public interface DataSourceRepositoryService {
    /**
     * 重新拉取数据源
     * @return
     */
    Boolean pullDataSource();

    /**
     * 删除不可用数据源
     * @return
     */
    Boolean removeDataSource();

}
