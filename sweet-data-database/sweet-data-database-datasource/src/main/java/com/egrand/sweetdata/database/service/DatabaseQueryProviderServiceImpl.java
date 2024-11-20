package com.egrand.sweetdata.database.service;

import cn.hutool.core.util.StrUtil;
import com.egrand.sweetdata.api.service.SweetApiExecutor;
import com.egrand.sweetdata.core.page.PageParams;
import com.egrand.sweetdata.core.provider.database.service.DatabaseQueryProviderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;
import java.util.Map;

@Slf4j
public class DatabaseQueryProviderServiceImpl implements DatabaseQueryProviderService {

    @Autowired
    private SweetApiExecutor sweetApiExecutor;

    @Override
    public List<Map<String, Object>> preViewList(String dsCode, String sql) throws Exception {
        String script = "";
        if (StrUtil.isNotEmpty(dsCode))
            script = "let result = db.ds('" + dsCode + "').camel().select('" + sql + "');return result;";
        else
            script = "let result = db.camel().select('" + sql + "');return result;";
        return sweetApiExecutor.execute(script);
    }

    @Override
    public Object preViewPageBySql(String dsCode, String sql, PageParams pageParams) throws Exception {
        StringBuffer scriptBuffer = new StringBuffer();
        scriptBuffer.append("let result = db");
        if (StrUtil.isNotEmpty(dsCode))
            scriptBuffer.append(".ds('" + dsCode + "')");
        scriptBuffer.append(".camel()");
        scriptBuffer.append(".page1('" + sql + "'," + pageParams.getPage() + "," + pageParams.getLimit() + ");");
        scriptBuffer.append("return result;");
        return sweetApiExecutor.execute(scriptBuffer.toString());
    }

    @Override
    public Object preViewPageByTableName(String dsCode, String tableName, PageParams pageParams) throws Exception {
        StringBuffer scriptBuffer = new StringBuffer();
        scriptBuffer.append("let result = db");
        if (StrUtil.isNotEmpty(dsCode))
            scriptBuffer.append(".ds('" + dsCode + "')");
        scriptBuffer.append(".camel()");
        scriptBuffer.append(".table('" + tableName + "')");
        List<String> columns = pageParams.getFieldList();
        if (null != columns && columns.size() != 0) {
            scriptBuffer.append(".columns(");
            for (int i = 0; i < columns.size(); i++) {
                if (i == 0)
                    scriptBuffer.append("'" + columns.get(i) + "'");
                else
                    scriptBuffer.append(",'" + columns.get(i) + "'");
            }
            scriptBuffer.append(")");
        }
        scriptBuffer.append(".page1(" + pageParams.getPage() + "," + pageParams.getLimit() + ");");
        scriptBuffer.append("return result;");
        return sweetApiExecutor.execute(scriptBuffer.toString());
    }

    @Override
    public int getCountByTableName(String dsCode, String tableName) throws Exception {
        StringBuffer scriptBuffer = new StringBuffer();
        scriptBuffer.append("let result = db");
        scriptBuffer.append(".table('" + tableName + "')");
        scriptBuffer.append(".count();");
        scriptBuffer.append("return result;");
        return sweetApiExecutor.execute(scriptBuffer.toString());
    }

    @Override
    public int getCountBySql(String dsCode, String sql) throws Exception {
        StringBuffer scriptBuffer = new StringBuffer();
        scriptBuffer.append("let result = db");
        scriptBuffer.append(".sql('" + sql + "')");
        scriptBuffer.append(".count();");
        scriptBuffer.append("return result;");
        return sweetApiExecutor.execute(scriptBuffer.toString());
    }

    @Override
    public int deleteByTableName(String dsCode, String tableName) throws Exception {
        StringBuffer scriptBuffer = new StringBuffer();
        scriptBuffer.append("let result = db");
        scriptBuffer.append(".table('" + tableName + "')");
        scriptBuffer.append(".where().eq('1', '1')");
        scriptBuffer.append(".delete();");
        scriptBuffer.append("return result;");
        return sweetApiExecutor.execute(scriptBuffer.toString());
    }
}
