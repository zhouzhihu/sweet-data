package com.egrand.sweetdata.core.provider.database.service;


import cn.hutool.json.JSONObject;
import com.egrand.sweetdata.core.page.PageParams;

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
     * 根据sql获取分页执行脚本
     * @param dsCode 数据源编码
     * @param sql SQL语句
     * @param filtersJsonObject 搜索条件JSONObject
     * @return 执行脚本
     * @throws Exception
     */
    String getPageScriptBySql(String dsCode, String sql, JSONObject filtersJsonObject) throws Exception;

    /**
     * 根据表名获取分页执行脚本
     * @param dsCode 数据源编码
     * @param tableName 表名
     * @param columnList 显示列名
     * @param filtersJsonObject 搜索条件JSONObject
     * @return 执行脚本
     * @throws Exception
     */
    String getPageScriptByTableName(String dsCode, String tableName, List<String> columnList, JSONObject filtersJsonObject) throws Exception;

    /**
     * 根据语句sql查询数据分页
     * @param dsCode 数据源编码
     * @param sql SQL语句
     * @param pageParams 分页参数
     * @return 模型数据
     */
    Object preViewPageBySql(String dsCode, String sql, PageParams pageParams) throws Exception;

    /**
     * 根据表名和查询字段查询数据分页
     * @param dsCode 数据源编码
     * @param tableName 表名
     * @param pageParams 分页参数
     * @return 模型数据
     * @throws Exception
     */
    Object preViewPageByTableName(String dsCode, String tableName, PageParams pageParams) throws Exception;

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
     * 获取记录数
     * @param dsCode 数据源编码
     * @param sql 查询SQL
     * @param params SQL参数
     * @return 记录数
     * @throws Exception
     */
    int getCountBySql(String dsCode, String sql, Map<String, Object> params) throws Exception;

    /**
     * 删除表格数据
     * @param dsCode 数据源编码
     * @param tableName 表名
     * @return 删除记录个数
     * @throws Exception
     */
    int deleteByTableName(String dsCode, String tableName) throws Exception;

    /**
     * 获取查总数的sql
     * @param jdbcUrl jdbc连接URL
     * @param sql 原始SQL
     * @return 分页 count SQL
     */
    String getCountSql(String jdbcUrl, String sql);

    /**
     * 获取分页sql
     * @param jdbcUrl jdbc连接URL
     * @param sql      原始SQL
     * @return 返回分页SQL
     */
    String getPageSql(String jdbcUrl, String sql);
}
