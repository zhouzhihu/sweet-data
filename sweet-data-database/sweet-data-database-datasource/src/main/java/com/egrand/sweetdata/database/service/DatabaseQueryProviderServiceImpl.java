package com.egrand.sweetdata.database.service;

import cn.hutool.core.util.StrUtil;
import com.egrand.sweetdata.api.service.SweetApiExecutor;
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
    public Object preViewPage(String dsCode, String sql, long page, long limit) throws Exception {
        String script = "";
        if (StrUtil.isNotEmpty(dsCode))
            script = "let result = db.ds('" + dsCode + "').camel().page1('" + sql + "'," + page + "," + limit + ");return result;";
        else
            script = "let result = db.camel().page1('" + sql + "'," + page + "," + limit + ");return result;";
        return sweetApiExecutor.execute(script);
    }
}
