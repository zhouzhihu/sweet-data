package com.egrand.sweetdata.core.mybatis;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.enums.SqlKeyword;
import com.egrand.sweetdata.core.utils.ConditionUtil;
import com.egrand.sweetdata.core.utils.EgdAssert;
import com.egrand.sweetdata.core.utils.StringUtil;
import lombok.extern.slf4j.Slf4j;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * QueryToWrapper
 *
 */
@Slf4j
public class QueryToWrapper<T> {

    /**
     * 获取${xxx}里面的占位符xxx，正则表达式
     */
    public static final Pattern REGEXP = Pattern.compile("\\$\\{([^}]*)\\}");

    public void parseCondition(Wrapper<T> wrapper, JSONObject dataPriviRules, String parentOp) throws Exception {
        if (null == dataPriviRules || dataPriviRules.isEmpty()) {
            return;
        }
        JSONArray rules = dataPriviRules.getJSONArray("rules");
        JSONArray groups = dataPriviRules.getJSONArray("groups");
        String op = dataPriviRules.getStr("op");

        Consumer<QueryWrapper> consumer = i -> {
            try {
                if (null != rules && rules.size() > 0) {
                    addCondition(i, rules, op);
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
                            parseCondition(i, group, op);
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        };
        Method method = ((QueryWrapper<T>) wrapper).getClass().getMethod(parentOp, Consumer.class);
        method.invoke(wrapper, consumer);
    }

    private void addCondition(QueryWrapper<T> queryWrapper, JSONArray rules, String operator) throws Exception {
        Method m;
        for(int i = 0; i < rules.size(); i++){
            JSONObject filter = rules.getJSONObject(i);
            String field = StringUtil.camelToUnderline(filter.getStr("field"));
            String op = filter.getStr("op");
            Object value = filter.get("value");
            if(ConditionUtil.IN.equals(op) || ConditionUtil.NOT_IN.equals(op)){
                m = queryWrapper.getClass().getMethod(op, Object.class, Collection.class);
                m.invoke(queryWrapper, field, value);
            }else if(ConditionUtil.IS_NULL.equals(op) || ConditionUtil.IS_NOT_NULL.equals(op)){
                m = queryWrapper.getClass().getMethod(op, Object.class);
                m.invoke(queryWrapper, field);
            }else if(ConditionUtil.BETWEEN.equals(op)) {
                List<Object> values = JSONUtil.parseArray(value.toString());
                if (null != values && values.size() > 1) {
                    if (null != values.get(0) && null != values.get(1)) {
                        m = queryWrapper.getClass().getMethod(op, Object.class, Object.class, Object.class);
                        m.invoke(queryWrapper, field, values.get(0), values.get(1));
                    } else if (null != values.get(0) && null == values.get(1)) {
                        m = queryWrapper.getClass().getMethod(ConditionUtil.ge, Object.class, Object.class);
                        m.invoke(queryWrapper, field, values.get(0));
                    } else if (null == values.get(0) && null != values.get(1)) {
                        m = queryWrapper.getClass().getMethod(ConditionUtil.LE, Object.class, Object.class);
                        m.invoke(queryWrapper, field, values.get(1));
                    }
                } else {
                    log.warn("区间查询必须要有两个值！");
                }
            } else if (ConditionUtil.NOT_BETWEEN.equals(op)) {
                List<Object> values = JSONUtil.parseArray(value.toString());
                if (null != values && values.size() > 1) {
                    if (null == values.get(0) || null == values.get(1)) {
                        EgdAssert.isFalse(true, "区间查询必须要有两个值，且不能为空！");
                    }
                    m = queryWrapper.getClass().getMethod(op, Object.class, Object.class, Object.class);
                    m.invoke(queryWrapper, field, values.get(0), values.get(1));
                } else {
                    log.warn("区间查询必须要有两个值！");
                }
            }else {
                m = queryWrapper.getClass().getMethod(op, Object.class, Object.class);
                m.invoke(queryWrapper, field, value);
            }
            if (i != (rules.size() - 1) && SqlKeyword.OR.toString().equalsIgnoreCase(operator)) {
                m = queryWrapper.getClass().getMethod(operator);
                m.invoke(queryWrapper);
            }
        }
    }
}
