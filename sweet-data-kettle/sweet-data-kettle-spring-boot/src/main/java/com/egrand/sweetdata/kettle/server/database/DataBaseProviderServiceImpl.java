package com.egrand.sweetdata.kettle.server.database;

import com.egrand.sweetdata.core.interceptor.ResultBody;
import com.egrand.sweetdata.core.provider.database.DataSourceWrap;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
import com.egrand.sweetdata.core.provider.database.vo.CreateTableVO;
import com.egrand.sweetdata.core.provider.database.vo.ExecuteDDLVO;
import com.egrand.sweetdata.core.provider.database.vo.FieldsInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.pentaho.di.core.database.Database;
import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.core.exception.KettleDatabaseException;
import org.pentaho.di.core.row.RowMeta;
import org.pentaho.di.core.row.RowMetaInterface;
import org.pentaho.di.core.row.ValueMetaInterface;
import org.pentaho.di.core.row.value.*;
import org.pentaho.di.core.util.StringUtil;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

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
            Boolean use_autoinc = createTableVO.isUse_autoinc();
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
