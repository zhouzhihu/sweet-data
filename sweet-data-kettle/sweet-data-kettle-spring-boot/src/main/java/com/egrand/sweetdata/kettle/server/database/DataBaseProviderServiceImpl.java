package com.egrand.sweetdata.kettle.server.database;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.egrand.sweetdata.core.interceptor.ResultBody;
import com.egrand.sweetdata.core.provider.database.DataSourceWrap;
import com.egrand.sweetdata.core.provider.database.dto.*;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
import com.egrand.sweetdata.core.provider.database.vo.CreateTableVO;
import com.egrand.sweetdata.core.provider.database.vo.ExecuteDDLVO;
import com.egrand.sweetdata.core.provider.database.vo.FieldsInfoVO;
import com.egrand.sweetdata.core.utils.JsonUtils;
import com.egrand.sweetdata.kettle.server.database.vo.ConnectionDetailVO;
import com.egrand.sweetdata.kettle.server.utils.JdbcUtils;
import com.egrand.sweetdata.kettle.server.utils.json.JSONLinkedObject;
import com.egrand.sweetdata.kettle.server.utils.json.XML;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang.StringUtils;
import org.pentaho.di.core.database.Database;
import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.core.database.DatabaseTestResults;
import org.pentaho.di.core.exception.KettleDatabaseException;
import org.pentaho.di.core.row.RowMeta;
import org.pentaho.di.core.row.RowMetaInterface;
import org.pentaho.di.core.row.ValueMetaInterface;
import org.pentaho.di.core.row.value.*;
import org.pentaho.di.core.util.StringUtil;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
public class DataBaseProviderServiceImpl implements DataBaseProviderService {
    @Override
    public ResultBody<String> getCreateTableDDL(DataSourceWrap dataSourceWrap, CreateTableVO createTableVO) {
        Database database = null;
        try {
            database = generateDataBase(dataSourceWrap, createTableVO.getDatabaseName());
            List<FieldsInfoVO> fieldsInfoVOS = createTableVO.getFieldsInfos();
            RowMetaInterface rowMetaInterface = new RowMeta();
            for (FieldsInfoVO fieldsInfoVO : fieldsInfoVOS) {
                String name = removeSelfQuoteStr(fieldsInfoVO.getName());
                ValueMetaInterface valueMetaInterface;
                switch (ValueMetaInterface.getTypeCode(fieldsInfoVO.getType())) {
                    case ValueMetaInterface.TYPE_NONE:
                        valueMetaInterface = new ValueMetaNone();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(fieldsInfoVO.getLength());
                        valueMetaInterface.setPrecision(fieldsInfoVO.getPrecision());
                        break;
                    case ValueMetaInterface.TYPE_NUMBER:
                        valueMetaInterface = new ValueMetaNumber();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(fieldsInfoVO.getLength());
                        valueMetaInterface.setPrecision(fieldsInfoVO.getPrecision() < 0 ? 0 : fieldsInfoVO.getPrecision());
                        break;
                    case ValueMetaInterface.TYPE_STRING:
                        valueMetaInterface = new ValueMetaString();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(fieldsInfoVO.getLength());
                        valueMetaInterface.setPrecision(fieldsInfoVO.getPrecision());
                        break;
                    case ValueMetaInterface.TYPE_DATE:
                        valueMetaInterface = new ValueMetaDate();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(fieldsInfoVO.getLength());
                        valueMetaInterface.setPrecision(fieldsInfoVO.getPrecision());
                        break;
                    case ValueMetaInterface.TYPE_BOOLEAN:
                        valueMetaInterface = new ValueMetaBoolean();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(fieldsInfoVO.getLength());
                        valueMetaInterface.setPrecision(fieldsInfoVO.getPrecision());
                        break;
                    case ValueMetaInterface.TYPE_INTEGER:
                        valueMetaInterface = new ValueMetaInteger();
                        valueMetaInterface.setName(name);

                        valueMetaInterface.setLength(fieldsInfoVO.getLength());
                        valueMetaInterface.setPrecision(fieldsInfoVO.getPrecision());
                        break;
                    case ValueMetaInterface.TYPE_BIGNUMBER:
                        valueMetaInterface = new ValueMetaBigNumber();
                        valueMetaInterface.setName(name);

                        valueMetaInterface.setLength(fieldsInfoVO.getLength());
                        valueMetaInterface.setPrecision(fieldsInfoVO.getPrecision() < 0 ? 0 : fieldsInfoVO.getPrecision());
                        break;
                    case ValueMetaInterface.TYPE_SERIALIZABLE:
                        valueMetaInterface = new ValueMetaSerializable();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(fieldsInfoVO.getLength());
                        valueMetaInterface.setPrecision(fieldsInfoVO.getPrecision());
                        break;
                    case ValueMetaInterface.TYPE_BINARY:
                        valueMetaInterface = new ValueMetaBinary();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(fieldsInfoVO.getLength());
                        valueMetaInterface.setPrecision(fieldsInfoVO.getPrecision());
                        break;
                    case ValueMetaInterface.TYPE_TIMESTAMP:
                        valueMetaInterface = new ValueMetaTimestamp();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(fieldsInfoVO.getLength());
                        valueMetaInterface.setPrecision(fieldsInfoVO.getPrecision());
                        break;
                    case ValueMetaInterface.TYPE_INET:
                        valueMetaInterface = new ValueMetaInternetAddress();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(fieldsInfoVO.getLength());
                        valueMetaInterface.setPrecision(fieldsInfoVO.getPrecision());
                        break;
                    default:
                        return ResultBody.<String>failed().data("").msg("不支持的数据类型：" + fieldsInfoVO.getType());
                }
                rowMetaInterface.addValueMeta(valueMetaInterface);
            }
            String schema = createTableVO.getSchema();
            String tableName = schema != null && !schema.equals("") ? schema + "." + createTableVO.getTableName() : createTableVO.getTableName();
            String tk = createTableVO.getTk();
            Boolean use_autoinc = createTableVO.isUseAutoinc();
            String pk = createTableVO.getPk();
            boolean semicolon = createTableVO.isSemicolon();
            String createSql;
            DatabaseMeta databaseMeta = database.getDatabaseMeta();
            databaseMeta.quoteReservedWords(rowMetaInterface);
            String quotedTk = tk != null ? databaseMeta.quoteField(tk) : null;
            if (database.checkTableExists(createTableVO.getSchema(), createTableVO.getTableName())) {
                createSql = database.getAlterTableStatement(tableName, rowMetaInterface, quotedTk, use_autoinc, pk, semicolon);

                //没有变化
                if (StringUtil.isEmpty(createSql)) {
                    return ResultBody.<String>failed().data("").msg("无执行SQL");

                }
                return ResultBody.successDef(createSql);

            } else {
                createSql = database.getCreateTableStatement(tableName, rowMetaInterface, quotedTk, use_autoinc, pk, semicolon);
                log.info("create sql is :{}", createSql);
                if (createSql != null && !createSql.equals("")) {
                    return ResultBody.successDef(createSql);
                } else {
                    return ResultBody.<String>failed().data("").msg("建表语句生成失败！");

                }
            }

        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return ResultBody.<String>failed().data("").msg(e.getMessage());
        } finally {
            if (database != null) {
                database.disconnect();
            }
        }
    }

    @Override
    public ResultBody<Boolean> executeCreateDDL(DataSourceWrap dataSourceWrap, ExecuteDDLVO executeDDLVO) {
        Database database = null;
        PreparedStatement preparedStatement = null;
        try {
            database = generateDataBase(dataSourceWrap, executeDDLVO.getDatabaseName());
            //有多行sql同时执行的话，一条一条执行
            List<String> sqlList = Arrays.asList(executeDDLVO.getDdl().trim().replaceAll("\n", " ").split(";"));
            if (!sqlList.isEmpty()) {
                for (int i = 0; i < sqlList.size(); i++) {
                    if (StringUtils.isNotBlank(sqlList.get(i))) {
                        preparedStatement = database.prepareSQL(sqlList.get(i));
                        preparedStatement.execute();
                    }
                }
            }
            return ResultBody.ok();
        } catch (SQLException | KettleDatabaseException e) {
            return ResultBody.<Boolean>failed().msg(e.getMessage());
        } finally {
            if (preparedStatement != null) {
                try {
                    preparedStatement.close();
                } catch (SQLException throwables) {
                    throwables.printStackTrace();
                }
            }
            if (database != null) {
                database.disconnect();
            }
        }
    }

    @Override
    public String getDataBaseUrl(DatasourceDTO datasourceDTO) throws Exception {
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
        DatabaseMeta databaseMeta = new DatabaseMeta(projectFile);
        DatabaseTestResults databaseTestResults = databaseMeta.testConnectionSuccess();
        if (!databaseTestResults.isSuccess()) {
            log.error(databaseTestResults.getMessage());
            throw new RuntimeException("测试连接不通过");

        }
        return databaseMeta.getURL();
    }

    @Override
    public List<String> getSchemas(DatasourceDTO datasourceDTO) throws Exception {
        return JdbcUtils.getSchema(datasourceDTO);
    }

    @Override
    public List<String> getTables(DatasourceDTO datasourceDTO, String schema) throws Exception {
        if (StrUtil.isNotEmpty(schema))
            return JdbcUtils.getSchemaTable(datasourceDTO, schema);
        else
            return JdbcUtils.getNoSchemaTable(datasourceDTO);
    }

    @Override
    public List<String> getViews(DatasourceDTO datasourceDTO, String schema) throws Exception {
        if (StrUtil.isNotEmpty(schema))
            return JdbcUtils.getSchemaViews(datasourceDTO, schema);
        else
            return JdbcUtils.getNoSchemaView(datasourceDTO);
    }

    @Override
    public List<String> getSynonyms(DatasourceDTO datasourceDTO, String schema) throws Exception {
        if (StrUtil.isNotEmpty(schema))
            return JdbcUtils.getSchemaSynonyms(datasourceDTO, schema);
        else
            return JdbcUtils.getNoSchemaSynonyms(datasourceDTO);
    }

    @Override
    public List<String> getProcedures(DatasourceDTO datasourceDTO) throws Exception {
        return JdbcUtils.getProcedures(datasourceDTO);
    }

    @Override
    public BasicModelDTO getTableBasicModel(DatasourceDTO datasourceDTO, String schema, String tableName) throws Exception {
        return JdbcUtils.getTableBasicModel(datasourceDTO, schema, tableName);
    }

    @Override
    public List<BasicModelDTO> getTableBasicModel(DatasourceDTO datasourceDTO, String schema, List<String> tableNameList) throws Exception {
        return JdbcUtils.getTableBasicModel(datasourceDTO, schema, tableNameList);
    }

    @Override
    public List<BasicModelMetaDataDTO> getSqlModelMetaData(DatasourceDTO datasourceDTO, String sql) throws Exception {
        return JdbcUtils.getSqlModelMetaData(datasourceDTO, sql);
    }

    @Override
    public String getTableQuerySql(DatasourceDTO datasourceDTO, String schema, String tableName) throws Exception {
        return JdbcUtils.getTableQuerySql(datasourceDTO, schema, tableName);
    }

    @Override
    public List<Map<String, Object>> query(DatasourceDTO datasourceDTO, String querySql) throws Exception {
        return JdbcUtils.query(datasourceDTO, querySql);
    }

    @Override
    public Boolean dropTable(DatasourceDTO datasourceDTO, String schema, String tableName) throws Exception {
        return JdbcUtils.dropTable(datasourceDTO, schema, tableName);
    }

    private static String removeSelfQuoteStr(String str) {
        String finalStr = str.trim();
        if (str.startsWith("\"") && str.endsWith("\"")) {
            finalStr = finalStr.substring(1, finalStr.length() - 1);
        } else if (finalStr.startsWith("[") && finalStr.endsWith("]")) {
            finalStr = finalStr.substring(1, finalStr.length() - 1);
        } else if (finalStr.startsWith("`") && finalStr.endsWith("`")) {
            finalStr = finalStr.substring(1, finalStr.length() - 1);
        }
        return finalStr;
    }

    private Database generateDataBase(DataSourceWrap dataSourceWrap, String dataSourceId) throws SQLException {
        String name = dataSourceId;
        String type = dataSourceWrap.getDatabaseType();
        String access = null;
        String host = dataSourceWrap.getHost();
        String db = dataSourceWrap.getDb();
        String port = dataSourceWrap.getPort();
        String user = dataSourceWrap.getUser();
        String pass = dataSourceWrap.getPass();

        DatabaseMeta databaseMeta = new DatabaseMeta(name, type, access, host, db, port, user, pass);
        Database database = new Database(databaseMeta);
        database.setConnection(dataSourceWrap.getDataSource().getConnection());
        return database;
    }
}
