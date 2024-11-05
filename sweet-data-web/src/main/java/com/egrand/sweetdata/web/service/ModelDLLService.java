package com.egrand.sweetdata.web.service;

import com.egrand.sweetdata.core.web.EgdUser;

/**
 * 模型DLL服务接口
 */
public interface ModelDLLService {

    /**
     * 获取创建表语句
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return
     */
    String getCreateTableDDL(EgdUser egdUser, String id);

    /**
     * 执行创建表语句
     * @param egdUser 当前用户
     * @param id 模型ID
     * @return
     */
    Boolean executeCreateDDL(EgdUser egdUser, String id);

    /**
     * 执行创建表语句
     * @param egdUser 当前用户
     * @param id 模型ID
     * @param ddl 创建表语句
     * @return
     */
    Boolean executeCreateDDL(EgdUser egdUser, String id, String ddl);
}
