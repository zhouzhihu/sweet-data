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
     * 根据语句sql查询数据分页
     * @param dsCode 数据源编码
     * @param sql SQL语句
     * @param page 当前页
     * @param limit 限制条数
     * @return 模型数据
     */
    Object preViewPage(String dsCode, String sql, long page, long limit) throws Exception;

    /**
     * 根据表名和查询字段查询数据分页
     * @param dsCode 数据源编码
     * @param tableName 表名
     * @param columns 显示列集合
     * @param page 当前页
     * @param limit 限制条数
     * @return 模型数据
     * @throws Exception
     */
    Object preViewPage(String dsCode, String tableName, String[] columns, long page, long limit) throws Exception;

    /**
     * 获取记录数
     * @param dsCode 数据源编码
     * @param tableName 表名
     * @return 记录数
     * @throws Exception
     */
    int getCountByTableName(String dsCode, String tableName) throws Exception;

    /**
     * 获取记录数
     * @param dsCode 数据源编码
     * @param sql 查询SQL
     * @return 记录数
     * @throws Exception
     */
    int getCountBySql(String dsCode, String sql) throws Exception;

    /**
     * 删除表格数据
     * @param dsCode 数据源编码
     * @param tableName 表名
     * @return 删除记录个数
     * @throws Exception
     */
    int deleteByTableName(String dsCode, String tableName) throws Exception;
}
