package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.core.provider.database.dto.BasicModelDTO;
import com.egrand.sweetdata.core.provider.database.dto.BasicModelMetaDataDTO;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.DatabaseSaveDTO;
import com.egrand.sweetdata.web.model.dto.DatabaseUpdateDTO;
import com.egrand.sweetdata.web.model.entity.Database;
import com.egrand.sweetdata.web.model.vo.TableAndViewVO;

import java.util.List;
import java.util.Map;

/**
 * 数据库连接Service接口
 */
public interface DatabaseService extends IService<Database> {

    /**
     * 根据数据源编码查找数据库连接信息
     * @param code 数据源编码
     * @return
     */
    Database loadByDataSourceCode(String code);

    /**
     * 加载数据中台数据库
     * @return
     */
    Database loadPlatformDatabase();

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
    Boolean update(EgdUser egdUser, Long id, DatabaseUpdateDTO databaseUpdateDTO);

    /**
     * 删除数据连接
     * @param egdUser 当前用户
     * @param ids 数据连接ID集合
     * @return 是否成功
     */
    Boolean delete(EgdUser egdUser, List<Long> ids);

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

    /**
     * 测试数据连接是否成功
     * @param egdUser 当前用户
     * @param id 数据连接ID
     * @return 是否成功
     */
    Boolean testConnection(EgdUser egdUser, Long id);

    /**
     * 获取所有schema
     * @param egdUser 当前用户
     * @param id 数据连接ID
     * @return 所有schema
     */
    List<String> getSchemas(EgdUser egdUser, Long id);

    /**
     * 获取所有表
     * @param egdUser 当前用户
     * @param id 数据连接ID
     * @param schema 模式
     * @return 返回所有表
     */
    List<String> getTables(EgdUser egdUser, Long id, String schema);

    /**
     * 获取所有视图
     * @param egdUser 当前用户
     * @param id 数据连接ID
     * @param schema 模式
     * @return 返回所有视图
     */
    List<String> getViews(EgdUser egdUser, Long id, String schema);

    /**
     * 获取所有同义词
     * @param egdUser 当前用户
     * @param id 数据连接ID
     * @param schema 模式
     * @return 返回所有同义词
     */
    List<String> getSynonyms(EgdUser egdUser, Long id, String schema);

    /**
     * 获取所有存储过程
     * @param egdUser 当前用户
     * @param id 数据连接ID
     * @return 返回所有存储过程
     */
    List<String> getProcedures(EgdUser egdUser, Long id);

    /**
     * 获取所有表和视图
     * @param egdUser 当前用户
     * @param id 数据连接ID
     * @param schema 模式
     * @return 返回表和视图
     */
    TableAndViewVO getTableAndView(EgdUser egdUser, Long id, String schema);

    /**
     * 获取表基础模型信息
     * @param egdUser 当前用户
     * @param id 数据连接ID
     * @param schema 模式
     * @param tableName 表名
     * @return 返回表基础模型信息
     */
    BasicModelDTO getTableBasicModel(EgdUser egdUser, Long id, String schema, String tableName);

    /**
     * 获取表基础模型信息
     * @param egdUser 当前用户
     * @param id 数据连接ID
     * @param schema 模式
     * @param tableNameList 表名列表
     * @return 返回表基础模型信息集合
     */
    List<BasicModelDTO> getTableBasicModel(EgdUser egdUser, Long id, String schema, List<String> tableNameList);

    /**
     * 从SQL中获取模型结构
     * @param egdUser 当前用户
     * @param id 数据连接ID
     * @param sql sql语句
     * @return 返回模型结构
     */
    List<BasicModelMetaDataDTO> getSqlModelMetaData(EgdUser egdUser, Long id, String sql);

    /**
     * 获取表的查询sql
     * @param egdUser 当前用户
     * @param id 数据连接ID
     * @param schema 模式
     * @param tableName 表名
     * @return 返回表基础模型信息
     */
    String getTableQuerySql(EgdUser egdUser, Long id, String schema, String tableName);

    /**
     * 根据SQL查询数据
     * @param egdUser 当前用户
     * @param id 数据连接ID
     * @param querySql 模式
     * @return 查询结果数据
     */
    List<Map<String, Object>> query(EgdUser egdUser, Long id, String querySql);

    /**
     * 删除表
     * @param egdUser 当前用户
     * @param id 数据连接ID
     * @param schema 模式
     * @param tableName 表名
     * @return 是否成功
     */
    Boolean dropTable(EgdUser egdUser, Long id, String schema, String tableName);

    /**
     * 获取查总数的sql
     * @param code 数据源编码
     * @param sql 原始SQL
     * @return 分页 count SQL
     */
    String getCountSql(String code, String sql);

    /**
     * 获取分页sql
     * @param code 数据源编码
     * @param sql      原始SQL
     * @return 返回分页SQL
     */
    String getPageSql(String code, String sql);

    /**
     * 获取查总数的sql
     * @param jdbcUrl 数据连接字符串
     * @param sql 原始SQL
     * @return 分页 count SQL
     */
    String getCountSqlByJdbcUrl(String jdbcUrl, String sql);

    /**
     * 获取分页sql
     * @param jdbcUrl 数据连接字符串
     * @param sql      原始SQL
     * @return 返回分页SQL
     */
    String getPageSqlByJdbcUrl(String jdbcUrl, String sql);
}
