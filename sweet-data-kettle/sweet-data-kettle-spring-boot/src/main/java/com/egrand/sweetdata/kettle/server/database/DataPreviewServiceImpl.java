package com.egrand.sweetdata.kettle.server.database;

import com.egrand.sweetdata.core.interceptor.ErrorCode;
import com.egrand.sweetdata.core.provider.database.DataSourceWrap;
import com.egrand.sweetdata.core.provider.database.service.DataPreviewService;
import com.egrand.sweetdata.core.provider.database.vo.PreviewDataVO;
import com.egrand.sweetdata.core.provider.database.vo.PreviewDownloadVO;
import com.egrand.sweetdata.core.provider.database.vo.StepFieldVO;
import com.egrand.sweetdata.kettle.exception.DpException;
import com.egrand.sweetdata.kettle.server.utils.SqlEncoderUtil;
import jxl.write.WriteException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.poi.xssf.streaming.SXSSFCell;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.pentaho.di.core.database.Database;
import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.core.exception.KettleValueException;
import org.pentaho.di.core.row.RowMeta;
import org.pentaho.di.core.row.RowMetaInterface;
import org.pentaho.di.core.row.ValueMetaInterface;
import org.springframework.beans.factory.annotation.Value;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class DataPreviewServiceImpl implements DataPreviewService {

    /**
     * 最大下载数据行数
     */
    @Value("${dp.preview.downloadMaxRow:600000}")
    private int previewDownloadMaxRow;

    @Override
    public List<Map<String, Object>> previewData(DataSourceWrap dataSourceWrap, PreviewDataVO previewDataVO) {
        previewDataVO.setDataQuerySql(SqlEncoderUtil.decode(previewDataVO.getDataQuerySql()));
        try {
            return executeQuery(dataSourceWrap.getDatabaseType(), dataSourceWrap.getDataSource().getConnection()
                    , previewDataVO.getDataQuerySql(), 0, previewDataVO.getSize());
        } catch (Exception e) {
            throw new DpException(ErrorCode.CODE_60010.getCode(), "数据预览查询失败");
        }
    }

    @Override
    public void excelDownload(DataSourceWrap dataSourceWrap, PreviewDownloadVO previewDownloadVO,
                              HttpServletResponse response) {
        previewDownloadVO.setDataQuerySql(SqlEncoderUtil.decode(previewDownloadVO.getDataQuerySql()));
        String fileName = previewDownloadVO.getFileName();
        //设置文件名的编码,将不安全的文件名改为UTF-8
        try {
            fileName = URLEncoder.encode(fileName, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            log.error(e.getMessage());
        }

        //兼容不同浏览器的中文乱码问题
        response.setHeader("Content-disposition", "attachment;filename="
                + fileName + ".xlsx;filename*=utf-8''" + fileName + ".xlsx");
        // 定义输出类型
        response.setContentType("application/msexcel");
        response.setCharacterEncoding("UTF-8");

        try (ServletOutputStream outputStream = response.getOutputStream()) {
            // 生成excel文件并流式写出
            generateExcelAndWriteStream(dataSourceWrap, previewDownloadVO, false, outputStream);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new DpException(ErrorCode.CODE_60010.getCode(), "excel数据下载失败");
        }
    }

    @Override
    public void excelDownloadByNativeSql(DataSourceWrap dataSourceWrap, PreviewDownloadVO previewDownloadVO,
                                         HttpServletResponse response) {
        previewDownloadVO.setDataQuerySql(SqlEncoderUtil.decode(previewDownloadVO.getDataQuerySql()));
        String fileName = previewDownloadVO.getFileName();
        //设置文件名的编码,将不安全的文件名改为UTF-8
        try {
            fileName = URLEncoder.encode(fileName, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            log.error(e.getMessage());
        }

        //兼容不同浏览器的中文乱码问题
        response.setHeader("Content-disposition", "attachment;filename="
                + fileName + ".xlsx;filename*=utf-8''" + fileName + ".xlsx");
        // 定义输出类型
        response.setContentType("application/msexcel");
        response.setCharacterEncoding("UTF-8");

        try (ServletOutputStream outputStream = response.getOutputStream()) {
            // 生成excel文件并流式写出
            generateExcelAndWriteStream(dataSourceWrap, previewDownloadVO, true, outputStream);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new DpException(ErrorCode.CODE_60010.getCode(), "excel数据下载失败");
        }
    }

    /**
     * 执行查询
     *
     * @param databaseType 数据库类型
     * @param connection   connection
     * @param sql          查询sql
     * @param pageNo       页号
     * @param pageSize     每页大小
     * @return list map
     */
    public List<Map<String, Object>> executeQuery(String databaseType, Connection connection
            , String sql, int pageNo, int pageSize) {
        return executeQuery(databaseType, connection, sql, null, null, pageNo, pageSize);
    }

    /**
     * 执行查询
     *
     * @param databaseType 数据库类型
     * @param connection   connection
     * @param sql          查询sql
     * @param rowMeta      参数值类型
     * @param params       查询参数
     * @param pageNo       页号
     * @param pageSize     每页大小
     * @return list map
     */
    private List<Map<String, Object>> executeQuery(String databaseType, Connection connection
            , String sql, RowMeta rowMeta, List<Object> params, int pageNo, int pageSize) {
        List<Map<String, Object>> values = new ArrayList<>(pageSize / 2);

        final DatabaseMeta databaseMeta = new DatabaseMeta(""
                , databaseType, "JDBC", "", "", "", "", "");
        final Database database = new Database(databaseMeta);
        ResultSet resultSet = null;

        try {
            database.setConnection(connection);
            // 获取分页sql
            /*String pagingQuerySQL = databaseMeta.getDatabaseInterface().get(sql
                , pageNo, pageSize);*/

            String[] fieldNames = null;
            if (rowMeta == null) {
                resultSet = database.openQuery(sql);
            } else {
                resultSet = database.openQuery(sql, rowMeta, params.toArray());
            }

            Object[] row;
            while ((row = database.getRow(resultSet)) != null) {
                // 获取字段名
                if (fieldNames == null) {
                    fieldNames = database.getReturnRowMeta().getFieldNames();
                }

                // 数组转map
                final int columnCount = fieldNames.length;
                Map<String, Object> value = new HashMap<>(columnCount);
                for (int i = 0; i < columnCount; i++) {
                    value.put(fieldNames[i], row[i]);
                }

                values.add(value);
            }

        } catch (Exception e) {
            log.error("数据查询sql", e);
        } finally {
            if (resultSet != null) {
                try {
                    resultSet.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            database.disconnect();
        }

        return values;
    }

    /**
     * 生成excel并流式写出
     *
     * @param outputStream 输出流
     * @throws SQLException   sql执行错误
     * @throws IOException    excel生成错误
     * @throws WriteException 文件输出错误
     */
    private void generateExcelAndWriteStream(DataSourceWrap dataSourceWrap, PreviewDownloadVO previewDownloadVO, boolean useNativeSql, OutputStream outputStream) throws SQLException, IOException, WriteException {
        StepFieldVO[] stepFields = previewDownloadVO.getStepFields();

        // 构件查询sql
        StringBuilder querySqlBuilder = new StringBuilder();
        if (useNativeSql) {
            querySqlBuilder.append(previewDownloadVO.getDataQuerySql());
        } else {
            querySqlBuilder.append("select ");
            for (StepFieldVO stepField : stepFields) {
                querySqlBuilder.append(stepField.getFiledName()).append(",");
            }
            querySqlBuilder.setCharAt(querySqlBuilder.length() - 1, ' ');
            querySqlBuilder.append(" from (").append(previewDownloadVO.getDataQuerySql()).append(")");
        }
        final DatabaseMeta databaseMeta = new DatabaseMeta(""
                , dataSourceWrap.getDatabaseType(), "JDBC", "", "", "", "", "");
        final Database database = new Database(databaseMeta);

        ResultSet resultSet = null;
        SXSSFWorkbook book = null;

        try {
            // 获取数据库连接
            Connection connection = dataSourceWrap.getDataSource().getConnection();
            database.setConnection(connection);

            // 创建一个Excel文件对象
            book = new SXSSFWorkbook();

            SXSSFSheet sheet = book.createSheet("sheet1");

            SXSSFRow sxssfRow = sheet.createRow(0);

            // 设置表头，第一行内容
            for (int i = 0; i < stepFields.length; i++) {
                StepFieldVO stepField = stepFields[i];
                // 标题
                SXSSFCell cell = sxssfRow.createCell(i);
                cell.setCellValue(stepField.getFiledCname());
            }
            log.info("查询sql为：{}", querySqlBuilder);

            resultSet = database.openQuery(querySqlBuilder.toString());
            RowMetaInterface rowMeta = null;
            int rowCount = 0;
            int[] fieldsWidth = new int[0];
            while (true) {
                // 最大行限制
                if (rowCount++ > previewDownloadMaxRow) {
                    log.info("已超过下载最大数据量:{}，文件名:{}", rowCount, previewDownloadVO.getFileName());
                    break;
                }

                // 获取字段信息
                if (rowMeta == null) {
                    rowMeta = database.getReturnRowMeta();
                    fieldsWidth = new int[rowMeta.size()];
                }
                SXSSFRow sxssfRow1 = sheet.createRow(rowCount);
                // 获取值
                final Object[] row = database.getRow(resultSet);
                if (row == null || row.length == 0) {
                    break;
                }
                final int fieldSize = rowMeta.size();

                for (int i = 0; i < fieldSize; i++) {
                    // 输出excel
                    final ValueMetaInterface valueMeta = rowMeta.getValueMeta(i);

                    writeExcel(sxssfRow1, i, fieldsWidth, valueMeta, stepFields[i].getFiledCname(), row[i]);
                }
            }
            log.info("总行数:{}", rowCount);
            sheet.trackAllColumnsForAutoSizing();
            // 自动调整列大小
            int nFields = fieldsWidth.length;
            for (int i = 0; i < nFields; i++) {
                sheet.autoSizeColumn(i);
//                sheet.setColumnWidth(i, fieldsWidth[i]);
            }

            // 写入数据到目标文件
            book.write(outputStream);
        } catch (Exception e) {
            log.error("excel数据下载失败", e);

        } finally {
            if (resultSet != null) {
                resultSet.close();
            }
            database.disconnect();

            if (book != null) {
                try {
                    // 关闭
                    book.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 输出excel
     */
    private void writeExcel(SXSSFRow sxssfRow, int i
            , int[] fieldsWidth
            , ValueMetaInterface vMeta, String cname, Object v) throws WriteException, KettleValueException {
        // 创建Excel第一个选项卡对象

        // prepare auto size columns
        int vlen = cname.length();
        if (v != null) {
            vlen = Math.max(v.toString().trim().length(), vlen);
        }
        if (vlen > 0 && vlen > fieldsWidth[i]) {
            fieldsWidth[i] = vlen + 3;
        }

        switch (vMeta.getType()) {
            case ValueMetaInterface.TYPE_DATE: {
                if (v != null && vMeta.getDate(v) != null) {

                    SXSSFCell cell = sxssfRow.createCell(i);
                    cell.setCellValue(DateFormatUtils.format(vMeta.getDate(v), "yyyy-MM-dd HH:mm:ss"));

                }
                break;
            }
            default:
                // fallthrough
                // Output the data value as a string
            case ValueMetaInterface.TYPE_STRING:
                if (v != null) {
                    SXSSFCell cell = sxssfRow.createCell(i);
                    cell.setCellValue(vMeta.getString(v));
                }
                break;
            case ValueMetaInterface.TYPE_BOOLEAN:
                if (v != null) {
                    SXSSFCell cell = sxssfRow.createCell(i);
                    cell.setCellValue(vMeta.getBoolean(v));
                }
                break;
            case ValueMetaInterface.TYPE_BINARY: {

                if (v != null) {
                    SXSSFCell cell = sxssfRow.createCell(i);
                    cell.setCellValue(vMeta.getString(v));

                }
                break;
            }
            case ValueMetaInterface.TYPE_NUMBER:
                if (v != null) {
                    SXSSFCell cell = sxssfRow.createCell(i);
                    cell.setCellValue(vMeta.getNumber(v));
                }
                break;
            case ValueMetaInterface.TYPE_BIGNUMBER:
                if (v != null) {
                    SXSSFCell cell = sxssfRow.createCell(i);
                    cell.setCellValue(vMeta.getBigNumber(v).doubleValue());
                }
                break;
            case ValueMetaInterface.TYPE_INTEGER: {
                if (v != null) {

                    SXSSFCell cell = sxssfRow.createCell(i);
                    cell.setCellValue(vMeta.getNumber(v));
                }
                break;
            }
        }
    }
}
