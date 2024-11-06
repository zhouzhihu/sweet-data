package com.egrand.sweetdata.core.provider.database.service;

import com.egrand.sweetdata.core.provider.database.dto.BasicModelDTO;
import com.egrand.sweetdata.core.provider.database.dto.BasicModelMetaDataDTO;
import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;

import java.util.List;
import java.util.Map;

/**
 * 数据库服务接口，用于获取创建表SQL、执行创建表SQL、删除表等操作
 */
public interface DataBaseProviderService {
    /**
     * 建表语句生成
     * @param datasourceDTO 数据源实体
     * @param basicModelDTO 建表模型类
     * @return
     */
    String getCreateTableDDL(DatasourceDTO datasourceDTO, BasicModelDTO basicModelDTO) throws Exception;

    /**
     * 执行创建DLL语句
     * @param datasourceDTO 数据源实体
     * @param ddl 执行建表语句
     * @return
     */
    Boolean executeCreateDDL(DatasourceDTO datasourceDTO, String ddl) throws Exception;

    /**
     * 物化模型
     * @param datasourceDTO 数据源实体
     * @param basicModelDTO 建表模型类
     * @return
     */
    Boolean executeCreateDDL(DatasourceDTO datasourceDTO, BasicModelDTO basicModelDTO) throws Exception;

    /**
     * 获取数据库的URL连接字符串
     * @param datasourceDTO 数据源实体
     * @return 返回数据连接URL
     */
    String getDataBaseUrl(DatasourceDTO datasourceDTO) throws Exception;

    /**
     * 获取数据库的URL连接字符串
     * @param datasourceDTO 数据源实体
     * @return 返回数据连接URL
     */
    String getDataBaseXml(DatasourceDTO datasourceDTO);

    /**
     * 查询所有schema
     * @param datasourceDTO 数据源实体
     * @return 所有schema
     */
    List<String> getSchemas(DatasourceDTO datasourceDTO) throws Exception;

    /**
     * 获取所有表
     * @param datasourceDTO 数据源实体
     * @param schema 模式
     * @return 返回所有表
     * @throws Exception
     */
    List<String> getTables(DatasourceDTO datasourceDTO, String schema) throws Exception;

    /**
     * 获取所有视图
     * @param datasourceDTO 数据源实体
     * @param schema 模式
     * @return 返回所有视图
     * @throws Exception
     */
    List<String> getViews(DatasourceDTO datasourceDTO, String schema) throws Exception;

    /**
     * 获取所有同义词
     * @param datasourceDTO 数据源实体
     * @param schema 模式
     * @return 返回所有同义词
     * @throws Exception
     */
    List<String> getSynonyms(DatasourceDTO datasourceDTO, String schema) throws Exception;

    /**
     * 获取所有存储过程
     * @param datasourceDTO 数据源实体
     * @return 返回所有存储过程
     * @throws Exception
     */
    List<String> getProcedures(DatasourceDTO datasourceDTO) throws Exception;

    /**
     * 获取表基础模型信息
     * @param datasourceDTO 数据源实体
     * @param schema 模式
     * @param tableName 表名
     * @return 返回表基础模型信息
     * @throws Exception
     */
    BasicModelDTO getTableBasicModel(DatasourceDTO datasourceDTO, String schema, String tableName) throws Exception;

    /**
     * 获取表基础模型信息
     * @param datasourceDTO 数据源实体
     * @param schema 模式
     * @param tableNameList 表名称列表
     * @return 表基础模型信息
     * @throws Exception
     */
    List<BasicModelDTO> getTableBasicModel(DatasourceDTO datasourceDTO, String schema, List<String> tableNameList) throws Exception;

    /**
     * 从SQL中获取模型结构
     * @param datasourceDTO 数据源实体
     * @param sql SQL语句
     * @return 模型结构
     * @throws Exception
     */
    List<BasicModelMetaDataDTO> getSqlModelMetaData(DatasourceDTO datasourceDTO, String sql) throws Exception;

    /**
     * 获取表的查询sql
     * @param datasourceDTO 数据源实体
     * @param schema 模式
     * @param tableName 表名
     * @return Select语句
     * @throws Exception
     */
    String getTableQuerySql(DatasourceDTO datasourceDTO, String schema, String tableName) throws Exception;

    /**
     * 根据SQL查询数据
     * @param datasourceDTO 数据源实体
     * @param querySql 查询SQL
     * @return 查询结果数据
     * @throws Exception
     */
    List<Map<String, Object>> query(DatasourceDTO datasourceDTO, String querySql) throws Exception;

    /**
     * 删除表
     * @param datasourceDTO 数据源实体
     * @param schema 模式
     * @param tableName 表名
     * @return 是否成功
     */
    Boolean dropTable(DatasourceDTO datasourceDTO, String schema, String tableName) throws Exception;
}
