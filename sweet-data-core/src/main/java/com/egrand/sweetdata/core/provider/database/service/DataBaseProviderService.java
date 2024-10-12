package com.egrand.sweetdata.core.provider.database.service;

import com.egrand.sweetdata.core.interceptor.ResultBody;
import com.egrand.sweetdata.core.provider.database.DataSourceWrap;
import com.egrand.sweetdata.core.provider.database.vo.CreateTableVO;
import com.egrand.sweetdata.core.provider.database.vo.ExecuteDDLVO;

/**
 * 数据库服务接口，用于获取创建表SQL、执行创建表SQL、删除表等操作
 */
public interface DataBaseProviderService {
    /**
     * 建表语句生成
     * @param dataSourceWrap 数据源包装对象
     * @param createTableVO 建表实体类
     * @return
     */
    ResultBody<String> getCreateTableDDL(DataSourceWrap dataSourceWrap, CreateTableVO createTableVO);

    /**
     *
     * @param dataSourceWrap 数据源包装对象
     * @param executeDDLVO 执行建表语句实体
     * @return
     */
    ResultBody<Boolean> executeCreateDDL(DataSourceWrap dataSourceWrap, ExecuteDDLVO executeDDLVO);
}
