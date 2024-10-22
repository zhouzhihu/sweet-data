package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.DatabaseSaveDTO;
import com.egrand.sweetdata.web.model.dto.DatabaseUpdateDTO;
import com.egrand.sweetdata.web.model.entity.Database;
import java.util.List;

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

    /**
     * 保存数据连接
     * @param egdUser 当前用户
     * @param databaseSaveDTO 数据连接信息
     * @return 数据连接
     */
    Database save(EgdUser egdUser, DatabaseSaveDTO databaseSaveDTO);

    /**
     * 更新数据连接
     * @param egdUser 当前用户
     * @param id 更新实体ID
     * @param databaseUpdateDTO 数据连接信息
     * @return 是否更新成功
     */
    Boolean update(EgdUser egdUser, String id, DatabaseUpdateDTO databaseUpdateDTO);

    /**
     * 删除数据连接
     * @param egdUser 当前用户
     * @param ids 数据连接ID集合
     * @return 是否成功
     */
    Boolean delete(EgdUser egdUser, List<String> ids);

    /**
     * 获取所有数据连接
     * @param egdUser 当前用户
     * @return 数据连接列表
     */
    List<Database> list(EgdUser egdUser);

    /**
     * 获取数据连接分页信息
     * @param egdUser 当前用户
     * @param page 分页信息
     * @return 分页信息
     */
    IPage<Database> page(EgdUser egdUser, Page<Database> page);
}
