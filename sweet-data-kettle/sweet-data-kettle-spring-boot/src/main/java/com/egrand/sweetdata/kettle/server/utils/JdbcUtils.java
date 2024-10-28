package com.egrand.sweetdata.kettle.server.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.egrand.sweetdata.core.enums.DimensionMetricEnum;
import com.egrand.sweetdata.core.provider.database.dto.*;
import com.egrand.sweetdata.core.provider.database.vo.ModelFilterVO;
import com.egrand.sweetdata.core.utils.JsonUtils;
import com.egrand.sweetdata.kettle.server.database.dto.DatasourceExplainDTO;
import com.egrand.sweetdata.kettle.server.database.vo.ConnectionDetailVO;
import com.egrand.sweetdata.kettle.server.utils.json.JSONLinkedObject;
import com.egrand.sweetdata.kettle.server.utils.json.XML;
import org.apache.commons.lang.StringEscapeUtils;
import org.pentaho.di.core.database.Database;
import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.core.encryption.KettleTwoWayPasswordEncoder;
import org.pentaho.di.core.exception.KettleDatabaseException;
import org.pentaho.di.core.exception.KettleXMLException;
import org.pentaho.di.core.row.RowMetaInterface;
import org.pentaho.di.core.row.ValueMetaInterface;
import org.springframework.util.StringUtils;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JdbcUtils {
    private static final Pattern URL_PATTERN = Pattern.compile("([\\w.]+):(\\d+)[:/]?([\\w.]+)?");
    private static final Pattern TD_URL_PATTERN = Pattern.compile("([\\w.]+)/DATABASE=(\\w+).*DBS_PORT=(\\d+)");
    private static final KettleTwoWayPasswordEncoder PASSWORD_ENCODER = new KettleTwoWayPasswordEncoder();

    /**
     * 获取数据源的schema
     * @param datasourceDTO 数据源实体
     * @return 返回所有schema
     * @throws Exception
     */
    public static final List<String> getSchema(DatasourceDTO datasourceDTO) throws Exception {
        final Database database = getDatabaseConnect(datasourceDTO);
        try {
            return Arrays.asList(database.getSchemas());
        } finally {
            database.disconnect();
        }
    }

    /**
     * 获取没有schema的表
     * @param datasourceDTO 数据源实体
     * @return 返回所有表名
     * @throws Exception
     */
    public static List<String> getNoSchemaTable(DatasourceDTO datasourceDTO) throws Exception {
        final Database database = getDatabaseConnect(datasourceDTO);
        try {
            return Arrays.asList(database.getTablenames());
        } finally {
            database.disconnect();
        }
    }

    /**
     * 获取schema的表
     * @param datasourceDTO 数据源实体
     * @param schema 模式
     * @return 返回所有表名
     * @throws Exception
     */
    public static List<String> getSchemaTable(DatasourceDTO datasourceDTO, String schema) throws Exception {
        final Database database = getDatabaseConnect(datasourceDTO);
        try {
            final String[] tablenames = database.getTablenames(schema, true);
            List<String> tables = new ArrayList<>();
            for (String tablename : tablenames) {
                if (tablename.contains(".")) {
                    String[] table = tablename.split("\\.");
                    tables.add(table[1]);
                } else {
                    tables.add(tablename);
                }
            }
            return tables;
        } finally {
            database.disconnect();
        }
    }

    /**
     * 获取没有schema的视图
     * @param datasourceDTO 数据源实体
     * @return 返回所有视图名
     * @throws Exception
     */
    public static List<String> getNoSchemaView(DatasourceDTO datasourceDTO) throws Exception {
        final Database database = getDatabaseConnect(datasourceDTO);
        try {
            return Arrays.asList(database.getViews());
        } finally {
            database.disconnect();
        }
    }

    /**
     * 获取schema的视图
     * @param datasourceDTO 数据源实体
     * @param schema 模式
     * @return 返回所有视图名
     * @throws Exception
     */
    public static List<String> getSchemaViews(DatasourceDTO datasourceDTO, String schema) throws Exception  {
        final Database database = getDatabaseConnect(datasourceDTO);
        try {
            return Arrays.asList(database.getViews(schema, false));
        } finally {
            database.disconnect();
        }
    }

    /**
     * 获取没有schema的同义词
     * @param datasourceDTO 数据源实体
     * @return 返回所有同义词名
     * @throws Exception
     */
    public static List<String> getNoSchemaSynonyms(DatasourceDTO datasourceDTO) throws Exception {
        final Database database = getDatabaseConnect(datasourceDTO);
        try {
            return Arrays.asList(database.getSynonyms());
        } finally {
            database.disconnect();
        }
    }

    /**
     * 获取schema的同义词
     * @param datasourceDTO 数据源实体
     * @param schema 模式
     * @return 返回所有同义词名
     * @throws Exception
     */
    public static final List<String> getSchemaSynonyms(DatasourceDTO datasourceDTO, String schema) throws Exception {
        final Database database = getDatabaseConnect(datasourceDTO);
        try {
            return Arrays.asList(database.getSynonyms(schema, false));
        } finally {
            database.disconnect();
        }
    }

    /**
     * 获取存储过程
     * @param datasourceDTO 数据源实体
     * @return 返回所有存储过程
     * @throws Exception
     */
    public static final List<String> getProcedures(DatasourceDTO datasourceDTO) throws Exception {
        final Database database = getDatabaseConnect(datasourceDTO);
        try {
            return Arrays.asList(database.getProcedures());
        } finally {
            database.disconnect();
        }
    }

    /**
     * 获取表基础模型信息
     * @param datasourceDTO 数据源实体
     * @param schema 模式
     * @param tableName 表名称
     * @return 表基础模型信息
     * @throws Exception
     */
    public static BasicModelDTO getTableBasicModel(DatasourceDTO datasourceDTO, String schema, String tableName) throws Exception {
        final Database database = getDatabaseConnect(datasourceDTO);
        try {
            BasicModelDTO basicModelDTO = new BasicModelDTO();
            basicModelDTO.setTableName(tableName);
            basicModelDTO.setTableSchema(schema);
            List<BasicModelMetaDataDTO> basicModelMetaDataDTOList = new ArrayList<>();
            RowMetaInterface tableFields = database.getTableFieldsMeta(schema, tableName);
            for (int i = 0; i < tableFields.size(); i++) {
                final ValueMetaInterface valueMeta = tableFields.getValueMeta(i);
                // 字段信息
                final String fieldName = valueMeta.getName();
                final String fieldType = ValueMetaInterface.getTypeDescription(valueMeta.getType());
                final int length = valueMeta.getLength();
                final int precision = valueMeta.getPrecision();
                final String comments = valueMeta.getComments();
                BasicModelMetaDataDTO basicModelMetaDataDTO = new BasicModelMetaDataDTO();
                basicModelMetaDataDTO.setColumnName(fieldName);
                basicModelMetaDataDTO.setColumnChineseName(comments);
                basicModelMetaDataDTO.setColumnLength(length);
                basicModelMetaDataDTO.setColumnPrecision(precision);
                basicModelMetaDataDTO.setColumnType(fieldType);
                basicModelMetaDataDTO.setOrderNo((i + 1));
                if ("String".equals(fieldType) || "Date".equals(fieldType) || "Timestamp".equals(fieldType)) {
                    basicModelMetaDataDTO.setDimensionMetric(DimensionMetricEnum.DIMENSION.code());
                } else if ("Number".equals(fieldType) || "BigNumber".equals(fieldType) || "Integer".equals(fieldType)) {
                    basicModelMetaDataDTO.setDimensionMetric(DimensionMetricEnum.METRIC.code());
                } else {
                    basicModelMetaDataDTO.setDimensionMetric(DimensionMetricEnum.NULL.code());
                }
                basicModelMetaDataDTOList.add(basicModelMetaDataDTO);
            }
            basicModelDTO.setModelMetaDataList(basicModelMetaDataDTOList);
            return basicModelDTO;
        } finally {
            database.disconnect();
        }
    }

    /**
     * 获取表基础模型信息
     * @param datasourceDTO 数据源实体
     * @param schema 模式
     * @param tableNameList 表名称列表
     * @return 表基础模型信息
     * @throws Exception
     */
    public static List<BasicModelDTO> getTableBasicModel(DatasourceDTO datasourceDTO, String schema, List<String> tableNameList) throws Exception {
        final Database database = getDatabaseConnect(datasourceDTO);
        try {
            List<BasicModelDTO> basicModelDTOList = new ArrayList<>();
            for (String tableName : tableNameList) {
                BasicModelDTO basicModelDTO = new BasicModelDTO();
                basicModelDTO.setTableName(tableName);
                basicModelDTO.setTableSchema(schema);
                List<BasicModelMetaDataDTO> basicModelMetaDataDTOList = new ArrayList<>();
                RowMetaInterface tableFields = database.getTableFieldsMeta(schema, tableName);
                for (int i = 0; i < tableFields.size(); i++) {
                    final ValueMetaInterface valueMeta = tableFields.getValueMeta(i);
                    // 字段信息
                    final String fieldName = valueMeta.getName();
                    final String fieldType = ValueMetaInterface.getTypeDescription(valueMeta.getType());
                    final int length = valueMeta.getLength();
                    final int precision = valueMeta.getPrecision();
                    final String comments = valueMeta.getComments();
                    BasicModelMetaDataDTO basicModelMetaDataDTO = new BasicModelMetaDataDTO();
                    basicModelMetaDataDTO.setColumnName(fieldName);
                    basicModelMetaDataDTO.setColumnChineseName(comments);
                    basicModelMetaDataDTO.setColumnLength(length);
                    basicModelMetaDataDTO.setColumnPrecision(precision);
                    basicModelMetaDataDTO.setColumnType(fieldType);
                    basicModelMetaDataDTO.setOrderNo((i + 1));
                    if ("String".equals(fieldType) || "Date".equals(fieldType) || "Timestamp".equals(fieldType)) {
                        basicModelMetaDataDTO.setDimensionMetric(DimensionMetricEnum.DIMENSION.code());
                    } else if ("Number".equals(fieldType) || "BigNumber".equals(fieldType) || "Integer".equals(fieldType)) {
                        basicModelMetaDataDTO.setDimensionMetric(DimensionMetricEnum.METRIC.code());
                    } else {
                        basicModelMetaDataDTO.setDimensionMetric(DimensionMetricEnum.NULL.code());
                    }
                    basicModelMetaDataDTOList.add(basicModelMetaDataDTO);
                }
                basicModelDTO.setModelMetaDataList(basicModelMetaDataDTOList);
                basicModelDTOList.add(basicModelDTO);
            }
            return basicModelDTOList;
        } finally {
            database.disconnect();
        }
    }

    /**
     * 从SQL中获取模型结构
     * @param datasourceDTO 数据源实体
     * @param sql SQL语句
     * @return 模型结构
     * @throws Exception
     */
    public static List<BasicModelMetaDataDTO> getSqlModelMetaData(DatasourceDTO datasourceDTO, String sql) throws Exception {
        final Database database = getDatabaseConnect(datasourceDTO);
        List<BasicModelMetaDataDTO> list = new ArrayList<>();
        try {
            RowMetaInterface queryFields = database.getQueryFields(sql, false);
            List<ValueMetaInterface> valueMetaList = queryFields.getValueMetaList();
            for (int i = 0; i < valueMetaList.size(); i++) {
                ValueMetaInterface valueMeta = valueMetaList.get(i);
                // 字段信息
                final String fieldName = valueMeta.getName();
                final String fieldType = ValueMetaInterface.getTypeDescription(valueMeta.getType());
                final int length = valueMeta.getLength();
                final int precision = valueMeta.getPrecision();
                final String comments = valueMeta.getComments();
                BasicModelMetaDataDTO basicModelMetaDataDTO = new BasicModelMetaDataDTO();
                basicModelMetaDataDTO.setColumnName(fieldName);
                basicModelMetaDataDTO.setColumnChineseName(comments);
                basicModelMetaDataDTO.setColumnLength(length);
                basicModelMetaDataDTO.setColumnPrecision(precision);
                basicModelMetaDataDTO.setColumnType(fieldType);
                basicModelMetaDataDTO.setOrderNo((i + 1));
                if ("String".equals(fieldType) || "Date".equals(fieldType) || "Timestamp".equals(fieldType)) {
                    basicModelMetaDataDTO.setDimensionMetric(DimensionMetricEnum.DIMENSION.code());
                } else if ("Number".equals(fieldType) || "BigNumber".equals(fieldType) || "Integer".equals(fieldType)) {
                    basicModelMetaDataDTO.setDimensionMetric(DimensionMetricEnum.METRIC.code());
                } else {
                    basicModelMetaDataDTO.setDimensionMetric(DimensionMetricEnum.NULL.code());
                }
                list.add(basicModelMetaDataDTO);
            }
        } finally {
            database.disconnect();
        }
        return list;
    }

    /**
     * 获取表的查询sql
     * @param datasourceDTO 数据源实体
     * @param schema 模式
     * @param tableName 表名
     * @return Select语句
     * @throws Exception
     */
    public static String getTableQuerySql(DatasourceDTO datasourceDTO, String schema, String tableName) throws Exception {
        final Database database = getDatabaseConnect(datasourceDTO);
        try {
            DatabaseMeta databaseMeta = database.getDatabaseMeta();
            RowMetaInterface tableFields = database.getTableFieldsMeta(schema, tableName);
            if (tableFields.isEmpty()) {
                return null;
            } else {
                StringBuilder stringBuilder = new StringBuilder("select ");
                for (int i = 0, size = tableFields.size(); i < size; i++) {
                    stringBuilder.append(databaseMeta.quoteField(tableFields.getValueMeta(i).getName()) + ",");
                }
                stringBuilder.deleteCharAt(stringBuilder.length() - 1);
                if (StringUtils.isEmpty(schema)) {
                    stringBuilder.append(" from  " + tableName);
                } else {
                    stringBuilder.append(" from  " + schema + "." + tableName);
                }
                return stringBuilder.toString();
            }
        } finally {
            database.disconnect();
        }
    }

    /**
     * 查询数据
     * @param datasourceDTO 数据源实体
     * @param querySql 查询SQL
     * @return 数据结果
     * @throws Exception
     */
    public static List<Map<String, Object>> query(DatasourceDTO datasourceDTO, String querySql) throws Exception {
        final Database database = getDatabaseConnect(datasourceDTO);
        ResultSet resultSet = null;
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = database.prepareSQL(querySql);
            resultSet = preparedStatement.executeQuery();
            List<Map<String, Object>> list = new ArrayList<>();
            ResultSetMetaData rsmd = resultSet.getMetaData();
            List<String> columnList = new ArrayList<>();
            for (int i = 1; i < rsmd.getColumnCount() + 1; i++) {
                String columnName = rsmd.getColumnName(i);
                columnList.add(columnName);
            }
            while (resultSet.next()) {
                Map<String, Object> map = new HashMap<>();
                for (int i = 0, size = columnList.size(); i < size; i++) {
                    map.put(columnList.get(i), resultSet.getObject(i + 1));
                }
                list.add(map);
            }
            return list;
        } finally {
            if (resultSet != null) {
                resultSet.close();
            }
            if (preparedStatement != null) {
                preparedStatement.close();
            }
            database.disconnect();
        }
    }

    /**
     * 删除表
     * @param datasourceDTO 数据源实体
     * @param schema 模式
     * @param tableName 表名
     * @return 是否成功
     * @throws Exception
     */
    public static Boolean dropTable(DatasourceDTO datasourceDTO, String schema, String tableName) throws Exception {
        PreparedStatement preparedStatement = null;
        final Database database = getDatabaseConnect(datasourceDTO);
        try {
            String sql;
            if (StringUtils.isEmpty(schema)) {
                sql = "drop table " + tableName;
            } else {
                sql = "drop table " + schema + "." + tableName;
            }
            preparedStatement = database.prepareSQL(sql);
            boolean execute = preparedStatement.execute();
            if (execute) {
                return true;
            } else {
                return false;
            }
        } finally {
            if (preparedStatement != null) {
                preparedStatement.close();
            }
            database.disconnect();
        }
    }

    /**
     * 初始化数据库连接
     *
     * @param datasourceDTO
     * @return
     * @throws KettleDatabaseException
     */
    private static Database getDatabaseConnect(DatasourceDTO datasourceDTO) {
        ConnectionDetailVO connectionDetailVO = new ConnectionDetailVO();
        ConnectionDetailVO.ConnectionBean connectionBean = new ConnectionDetailVO.ConnectionBean();
        if (StrUtil.isNotEmpty(datasourceDTO.getDsConectorSetting())) {
            ConnectionDetailVO.ConnectionBean.AttributesBean attributesBean = new ConnectionDetailVO.ConnectionBean.AttributesBean();
            AdvancedParametersDTO advancedParametersDTO = JSONUtil.toBean(datasourceDTO.getDsConectorSetting(), AdvancedParametersDTO.class);
            List<ParameterDTO> optionsParameterVo = advancedParametersDTO.getOptionsParameter();
            List<ConnectionDetailVO.ConnectionBean.AttributesBean.AttributeBean> attributeBeanLis = new ArrayList<>();
            if (null != optionsParameterVo && optionsParameterVo.size() != 0) {
                for (ParameterDTO parameterVo : optionsParameterVo) {
                    ConnectionDetailVO.ConnectionBean.AttributesBean.AttributeBean attributeBean = new ConnectionDetailVO.ConnectionBean.AttributesBean.AttributeBean();
                    attributeBean.setCode(parameterVo.getCode());
                    attributeBean.setAttribute(parameterVo.getAttribute());
                    attributeBeanLis.add(attributeBean);
                }
            }
            attributesBean.setAttribute(attributeBeanLis);
            connectionBean.setAttributes(attributesBean);
        }

        connectionBean.setUsername(datasourceDTO.getDsUsername());
        connectionBean.setAccess(datasourceDTO.getAccess());
        connectionBean.setType(datasourceDTO.getDsType());
        connectionBean.setServer(datasourceDTO.getDbhost());
        connectionBean.setDatabase(datasourceDTO.getDatabase());
        connectionBean.setPassword(datasourceDTO.getDsPassword());
        connectionBean.setPort(datasourceDTO.getPort());
        connectionDetailVO.setConnection(connectionBean);
        String projectFile = StringEscapeUtils.unescapeXml(JsonUtils.toString(connectionDetailVO));
        projectFile = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + XML.toString(new JSONLinkedObject(projectFile));
        DatabaseMeta databaseMeta = null;
        try {
            databaseMeta = new DatabaseMeta(projectFile);
            databaseMeta.setName(datasourceDTO.getDsName());
        } catch (KettleXMLException e) {
            throw new RuntimeException(e);
        }

        final Database database = new Database(databaseMeta);
        try {
            database.connect();
        } catch (KettleDatabaseException e) {
            throw new RuntimeException(e);
        }
        return database;
    }
}
