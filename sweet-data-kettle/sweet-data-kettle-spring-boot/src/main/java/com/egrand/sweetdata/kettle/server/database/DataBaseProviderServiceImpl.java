package com.egrand.sweetdata.kettle.server.database;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.interceptor.ResultBody;
import com.egrand.sweetdata.core.provider.database.DataSourceWrap;
import com.egrand.sweetdata.core.provider.database.dto.*;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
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
    public String getCreateTableDDL(DatasourceDTO datasourceDTO, BasicModelDTO basicModelDTO) throws Exception {
        final Database database = JdbcUtils.getDatabaseConnect(datasourceDTO);
        try {
            List<BasicModelMetaDataDTO> modelMetaDataList = basicModelDTO.getModelMetaDataList();
            RowMetaInterface rowMetaInterface = new RowMeta();
            for (BasicModelMetaDataDTO basicModelMetaDataDTO : modelMetaDataList) {
                String name = removeSelfQuoteStr(basicModelMetaDataDTO.getColumnName());
                ValueMetaInterface valueMetaInterface;
                switch (ValueMetaInterface.getTypeCode(basicModelMetaDataDTO.getColumnType())) {
                    case ValueMetaInterface.TYPE_NONE:
                        valueMetaInterface = new ValueMetaNone();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(basicModelMetaDataDTO.getColumnLength());
                        valueMetaInterface.setPrecision(basicModelMetaDataDTO.getColumnPrecision());
                        valueMetaInterface.setComments(basicModelMetaDataDTO.getColumnChineseName());
                        break;
                    case ValueMetaInterface.TYPE_NUMBER:
                        valueMetaInterface = new ValueMetaNumber();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(basicModelMetaDataDTO.getColumnLength());
                        valueMetaInterface.setPrecision(basicModelMetaDataDTO.getColumnPrecision() < 0 ? 0 : basicModelMetaDataDTO.getColumnPrecision());
                        valueMetaInterface.setConversionMask(basicModelMetaDataDTO.getColumnFormat());
                        valueMetaInterface.setComments(basicModelMetaDataDTO.getColumnChineseName());
                        break;
                    case ValueMetaInterface.TYPE_STRING:
                        valueMetaInterface = new ValueMetaString();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(basicModelMetaDataDTO.getColumnLength());
                        valueMetaInterface.setPrecision(basicModelMetaDataDTO.getColumnPrecision());
                        valueMetaInterface.setComments(basicModelMetaDataDTO.getColumnChineseName());
                        break;
                    case ValueMetaInterface.TYPE_DATE:
                        valueMetaInterface = new ValueMetaDate();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(basicModelMetaDataDTO.getColumnLength());
                        valueMetaInterface.setPrecision(basicModelMetaDataDTO.getColumnPrecision());
                        valueMetaInterface.setConversionMask(basicModelMetaDataDTO.getColumnFormat());
                        valueMetaInterface.setComments(basicModelMetaDataDTO.getColumnChineseName());
                        break;
                    case ValueMetaInterface.TYPE_BOOLEAN:
                        valueMetaInterface = new ValueMetaBoolean();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(basicModelMetaDataDTO.getColumnLength());
                        valueMetaInterface.setPrecision(basicModelMetaDataDTO.getColumnPrecision());
                        valueMetaInterface.setComments(basicModelMetaDataDTO.getColumnChineseName());
                        break;
                    case ValueMetaInterface.TYPE_INTEGER:
                        valueMetaInterface = new ValueMetaInteger();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(basicModelMetaDataDTO.getColumnLength());
                        valueMetaInterface.setPrecision(basicModelMetaDataDTO.getColumnPrecision());
                        valueMetaInterface.setConversionMask(basicModelMetaDataDTO.getColumnFormat());
                        valueMetaInterface.setComments(basicModelMetaDataDTO.getColumnChineseName());
                        break;
                    case ValueMetaInterface.TYPE_BIGNUMBER:
                        valueMetaInterface = new ValueMetaBigNumber();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(basicModelMetaDataDTO.getColumnLength());
                        valueMetaInterface.setPrecision(basicModelMetaDataDTO.getColumnPrecision() < 0 ? 0 : basicModelMetaDataDTO.getColumnPrecision());
                        valueMetaInterface.setConversionMask(basicModelMetaDataDTO.getColumnFormat());
                        valueMetaInterface.setComments(basicModelMetaDataDTO.getColumnChineseName());
                        break;
                    case ValueMetaInterface.TYPE_SERIALIZABLE:
                        valueMetaInterface = new ValueMetaSerializable();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(basicModelMetaDataDTO.getColumnLength());
                        valueMetaInterface.setPrecision(basicModelMetaDataDTO.getColumnPrecision());
                        valueMetaInterface.setComments(basicModelMetaDataDTO.getColumnChineseName());
                        break;
                    case ValueMetaInterface.TYPE_BINARY:
                        valueMetaInterface = new ValueMetaBinary();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(basicModelMetaDataDTO.getColumnLength());
                        valueMetaInterface.setPrecision(basicModelMetaDataDTO.getColumnPrecision());
                        valueMetaInterface.setComments(basicModelMetaDataDTO.getColumnChineseName());
                        break;
                    case ValueMetaInterface.TYPE_TIMESTAMP:
                        valueMetaInterface = new ValueMetaTimestamp();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(basicModelMetaDataDTO.getColumnLength());
                        valueMetaInterface.setPrecision(basicModelMetaDataDTO.getColumnPrecision());
                        valueMetaInterface.setConversionMask(basicModelMetaDataDTO.getColumnFormat());
                        valueMetaInterface.setComments(basicModelMetaDataDTO.getColumnChineseName());
                        break;
                    case ValueMetaInterface.TYPE_INET:
                        valueMetaInterface = new ValueMetaInternetAddress();
                        valueMetaInterface.setName(name);
                        valueMetaInterface.setLength(basicModelMetaDataDTO.getColumnLength());
                        valueMetaInterface.setPrecision(basicModelMetaDataDTO.getColumnPrecision());
                        valueMetaInterface.setComments(basicModelMetaDataDTO.getColumnChineseName());
                        break;
                    default:
                        throw new SweetMessageException("不支持的数据类型：" + basicModelMetaDataDTO.getColumnType());
                }
                rowMetaInterface.addValueMeta(valueMetaInterface);
            }
            String schema = basicModelDTO.getTableSchema();
            String tableName = schema != null && !schema.equals("") ? schema + "." + basicModelDTO.getTableName() : basicModelDTO.getTableName();
            String pk = "";
            Boolean use_autoinc = false;
            for (BasicModelMetaDataDTO basicModelMetaDataDTO : modelMetaDataList) {
                if (null != basicModelMetaDataDTO.getIsPk() && 1 == basicModelMetaDataDTO.getIsPk()) {
                    pk = basicModelMetaDataDTO.getColumnName();
                    if (null != basicModelMetaDataDTO.getUseAutoinc() && 1 == basicModelMetaDataDTO.getUseAutoinc())
                        use_autoinc = true;
                }
            }
            boolean semicolon = false;
            String createSql;
            DatabaseMeta databaseMeta = database.getDatabaseMeta();
            databaseMeta.quoteReservedWords(rowMetaInterface);
            if (database.checkTableExists(basicModelDTO.getTableSchema(), basicModelDTO.getTableName())) {
                createSql = database.getAlterTableStatement(tableName, rowMetaInterface, null, use_autoinc, pk, semicolon);
                return createSql;

            } else {
                createSql = database.getCreateTableStatement(tableName, rowMetaInterface, null, use_autoinc, pk, semicolon);
                log.info("create sql is :{}", createSql);
                if (createSql != null && !createSql.equals("")) {
                    return createSql;
                } else {
                    throw new SweetMessageException("建表语句生成失败！");
                }
            }
        } finally {
            database.disconnect();
        }
    }

    @Override
    public Boolean executeCreateDDL(DatasourceDTO datasourceDTO, String ddl) throws Exception {
        final Database database = JdbcUtils.getDatabaseConnect(datasourceDTO);
        PreparedStatement preparedStatement = null;
        try {
            //有多行sql同时执行的话，一条一条执行
            List<String> sqlList = Arrays.asList(ddl.trim().replaceAll("\n", " ").split(";"));
            if (!sqlList.isEmpty()) {
                for (int i = 0; i < sqlList.size(); i++) {
                    if (StringUtils.isNotBlank(sqlList.get(i))) {
                        preparedStatement = database.prepareSQL(sqlList.get(i));
                        preparedStatement.execute();
                    }
                }
            }
            return true;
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
    public Boolean executeCreateDDL(DatasourceDTO datasourceDTO, BasicModelDTO basicModelDTO) throws Exception {
        String ddl = this.getCreateTableDDL(datasourceDTO, basicModelDTO);
        if (StrUtil.isEmpty(ddl))
            return true;
        return this.executeCreateDDL(datasourceDTO, ddl);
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
        connectionBean.setName(datasourceDTO.getDsName());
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
    public String getDataBaseXml(DatasourceDTO datasourceDTO) {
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
        connectionBean.setName(datasourceDTO.getDsName());
        connectionBean.setUsername(datasourceDTO.getDsUsername());
        connectionBean.setAccess(datasourceDTO.getAccess());
        connectionBean.setType(datasourceDTO.getDsType());
        connectionBean.setServer(datasourceDTO.getDbhost());
        connectionBean.setDatabase(datasourceDTO.getDatabase());
        connectionBean.setPassword(datasourceDTO.getDsPassword());
        connectionBean.setPort(datasourceDTO.getPort());
        connectionDetailVO.setConnection(connectionBean);
        String xml = StringEscapeUtils.unescapeXml(JsonUtils.toString(connectionDetailVO));
        xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + XML.toString(new JSONLinkedObject(xml));
        return xml;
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
