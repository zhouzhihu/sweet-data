package com.egrand.sweetdata.database.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.egrand.sweetdata.api.service.SweetApiExecutor;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.page.PageParams;
import com.egrand.sweetdata.core.provider.database.service.DatabaseQueryProviderService;
import com.egrand.sweetdata.core.utils.ConditionUtil;
import com.egrand.sweetdata.core.utils.StringUtil;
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
        scriptBuffer.append(".sql('" + sql + "')");
        JSONObject filtersJsonObject = pageParams.getFilters();
        if (null != filtersJsonObject && !filtersJsonObject.isEmpty()) {
            scriptBuffer.append(".where()");
            StringBuffer whereCondition = new StringBuffer();
            parseWhereCondition(whereCondition, filtersJsonObject);
            scriptBuffer.append(whereCondition);
        }
        scriptBuffer.append(".page1(" + pageParams.getPage() + "," + pageParams.getLimit() + ");");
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
        JSONObject filtersJsonObject = pageParams.getFilters();
        if (null != filtersJsonObject && !filtersJsonObject.isEmpty()) {
            scriptBuffer.append(".where()");
            StringBuffer whereCondition = new StringBuffer();
            parseWhereCondition(whereCondition, filtersJsonObject);
            scriptBuffer.append(whereCondition);
        }
        scriptBuffer.append(".page1(" + pageParams.getPage() + "," + pageParams.getLimit() + ");");
        scriptBuffer.append("return result;");
        return sweetApiExecutor.execute(scriptBuffer.toString());
    }

    /**
     * 拼装Where条件
     * @param whereCondition where条件字符串
     * @param dataPriviRules 筛选条件表达式
     * @throws SweetMessageException
     */
    private void parseWhereCondition(StringBuffer whereCondition, JSONObject dataPriviRules) throws SweetMessageException {
        if (null == dataPriviRules || dataPriviRules.isEmpty()) {
            return;
        }
        JSONArray rules = dataPriviRules.getJSONArray("rules");
        JSONArray groups = dataPriviRules.getJSONArray("groups");
        String op = dataPriviRules.getStr("op");
        if (null != rules && rules.size() > 0) {
            addCondition(whereCondition, rules, op);
        }
        if (null != groups && groups.size() > 0) {
            for (Object object : groups) {
                JSONObject group = (JSONObject) object;
                boolean hasRules = group.containsKey("rules")
                        && null != group.getJSONArray("rules")
                        && group.getJSONArray("rules").size() > 0;
                boolean hasGroups = group.containsKey("groups")
                        && null != group.getJSONArray("groups")
                        && group.getJSONArray("groups").size() > 0;
                if (hasRules || hasGroups) {
                    whereCondition.append("." + op + "().and(it => { return it");
                    parseWhereCondition(whereCondition, group);
                    whereCondition.append("})");
                }
            }
        }
    }

    /**
     * 拼装rule单个条件
     * @param whereCondition where条件字符串
     * @param rules 规则
     * @param operator 操作符号
     * @throws SweetMessageException
     */
    private void addCondition(StringBuffer whereCondition, JSONArray rules, String operator) throws SweetMessageException {
        for(int i = 0; i < rules.size(); i++) {
            JSONObject filter = rules.getJSONObject(i);
            String field = StringUtil.camelToUnderline(filter.getStr("field"));
            String op = filter.getStr("op");
            Object value = filter.get("value");
            // 在每个条件前增加父操作符
            whereCondition.append("." + operator + "()");
            // 构建单个Filter条件
            if(ConditionUtil.IN.equals(op) || ConditionUtil.NOT_IN.equals(op)){
                if (!(value instanceof JSONArray)) {
                    throw new SweetMessageException("in查询的值应该为JSON数组，请修正！");
                }
                if (value instanceof JSONArray) {
                    StringBuilder sb = new StringBuilder();
                    JSONArray valueJSONArray = (JSONArray)value;
                    for (int n = 0; n < valueJSONArray.size(); n++) {
                        Object item = valueJSONArray.get(n);
                        sb.append(this.parseValue(item));
                        if (n < valueJSONArray.size() - 1) {
                            sb.append(',');
                        }
                    }
                    if (StrUtil.isEmpty(sb.toString()))
                        throw new SweetMessageException("in查询的值未给定，请修正！");
                    whereCondition.append("." + op + "('" + field + "', [" + sb.toString() + "])");
                }
            } else if(ConditionUtil.IS_NULL.equals(op) || ConditionUtil.IS_NOT_NULL.equals(op)){
                whereCondition.append("." + op + "('" + field + "')");
            }else {
                whereCondition.append("." + op + "('" + field + "', " + this.parseValue(value) + ")");
            }
        }
    }

    /**
     * 根据值类型返回拼装内容
     * @param value 值
     * @return
     */
    private Object parseValue(Object value) {
        if (value instanceof String) {
            return "'" + value + "'";
        } else
            return value;
    }

    @Override
    public int getCountByTableName(String dsCode, String tableName) throws Exception {
        StringBuffer scriptBuffer = new StringBuffer();
        scriptBuffer.append("let result = db");
        if (StrUtil.isNotEmpty(dsCode))
            scriptBuffer.append(".ds('" + dsCode + "')");
        scriptBuffer.append(".table('" + tableName + "')");
        scriptBuffer.append(".count();");
        scriptBuffer.append("return result;");
        return sweetApiExecutor.execute(scriptBuffer.toString());
    }

    @Override
    public int getCountBySql(String dsCode, String sql) throws Exception {
        StringBuffer scriptBuffer = new StringBuffer();
        scriptBuffer.append("let result = db");
        if (StrUtil.isNotEmpty(dsCode))
            scriptBuffer.append(".ds('" + dsCode + "')");
        scriptBuffer.append(".sql('" + sql + "')");
        scriptBuffer.append(".count();");
        scriptBuffer.append("return result;");
        return sweetApiExecutor.execute(scriptBuffer.toString());
    }

    @Override
    public int deleteByTableName(String dsCode, String tableName) throws Exception {
        StringBuffer scriptBuffer = new StringBuffer();
        scriptBuffer.append("let result = db");
        if (StrUtil.isNotEmpty(dsCode))
            scriptBuffer.append(".ds('" + dsCode + "')");
        scriptBuffer.append(".table('" + tableName + "')");
        scriptBuffer.append(".where().eq('1', '1')");
        scriptBuffer.append(".delete();");
        scriptBuffer.append("return result;");
        return sweetApiExecutor.execute(scriptBuffer.toString());
    }
}
