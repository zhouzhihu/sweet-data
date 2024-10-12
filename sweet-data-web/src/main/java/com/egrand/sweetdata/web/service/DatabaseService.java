package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.web.model.entity.Database;

/**
 * 数据库连接Service接口
 */
public interface DatabaseService extends IService<Database> {

    /**
     * 根据数据源ID查找数据库连接信息
     * @param name 数据源名称
     * @return
     */
    Database loadByDataSourceId(String name);
}
