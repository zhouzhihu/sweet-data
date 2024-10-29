package com.egrand.sweetdata.core.provider.database.service;

import java.util.List;
import java.util.Map;

/**
 * 数据库查询接口
 */
public interface DatabaseQueryProviderService {

    /**
     * 预览数据列表
     * @param dsCode 数据源编码
     * @param sql SQL语句
     * @return 模型数据
     */
    List<Map<String, Object>> preViewList(String dsCode, String sql) throws Exception;

    /**
     * 预览数据分页
     * @param dsCode 数据源编码
     * @param sql SQL语句
     * @param page 当前页
     * @param limit 限制条数
     * @return 模型数据
     */
    Object preViewPage(String dsCode, String sql, long page, long limit) throws Exception;
}
