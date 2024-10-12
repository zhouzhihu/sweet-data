package com.egrand.sweetdata.database.provider;

import com.egrand.sweetapi.starter.db.DynamicRoutingDataSource;
import com.egrand.sweetapi.starter.db.provider.AbstractJdbcDataSourceProvider;
import com.egrand.sweetapi.starter.db.provider.DynamicDataSourceProvider;
import com.egrand.sweetapi.starter.db.spring.boot.autoconfigure.DataSourceProperty;
import com.egrand.sweetapi.starter.db.support.DdConstants;
import lombok.extern.slf4j.Slf4j;
import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

/**
 * 数据源资源服务提供者
 */
@Slf4j
public class DataSourceRepositoryProvider extends AbstractJdbcDataSourceProvider
        implements DynamicDataSourceProvider {

    public DataSourceRepositoryProvider(String url, String username, String password) {
        super(url, username, password);
    }

    @Override
    protected Map<String, DataSourceProperty> executeStmt(Statement statement) throws SQLException {
        ResultSet st = statement.executeQuery("select t.code, t.url, t.driver_class_name, t.user_name as username, t.password from egd_data_database t");
        Map<String, DataSourceProperty> maps = new HashMap<>();
        while(st.next()){
            String code = st.getString("code") + "_" + DdConstants.MASTER;
            DataSourceProperty dataSourceProperty = new DataSourceProperty();
            dataSourceProperty.setPoolName(code);
            dataSourceProperty.setUrl(st.getString("url"));
            dataSourceProperty.setUsername(st.getString("username"));
            dataSourceProperty.setPassword(st.getString("password"));
            dataSourceProperty.setDriverClassName(st.getString("driver_class_name"));
            maps.put(code, dataSourceProperty);
        }
        return maps;
    }

    public void execute(DataSource dataSource){
        log.info("init load tenant datasources");
        DynamicRoutingDataSource ds = (DynamicRoutingDataSource) dataSource;
        Map<String, DataSource> dataSourceMap = this.loadDataSources();
        for (Map.Entry<String, DataSource> dsItem : dataSourceMap.entrySet()) {
            ds.addDataSource(dsItem.getKey(), dsItem.getValue());
        }
    }
}
