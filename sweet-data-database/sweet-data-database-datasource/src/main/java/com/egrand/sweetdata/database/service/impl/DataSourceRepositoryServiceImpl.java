package com.egrand.sweetdata.database.service.impl;

import com.egrand.sweetapi.starter.db.DynamicRoutingDataSource;
import com.egrand.sweetapi.starter.db.creator.DataSourceCreator;
import com.egrand.sweetapi.starter.db.service.DataSourceService;
import com.egrand.sweetapi.starter.db.spring.boot.autoconfigure.DataSourceProperty;
import com.egrand.sweetdata.database.configure.DataSourceRepositoryProperties;
import com.egrand.sweetdata.database.provider.DataSourceRepositoryProvider;
import com.egrand.sweetdata.database.service.DataSourceRepositoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 数据源资源服务实现
 */
@Slf4j
public class DataSourceRepositoryServiceImpl implements DataSourceRepositoryService {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private DataSourceCreator dataSourceCreator;

    @Autowired
    private DataSourceRepositoryProperties dataSourceRepositoryProperties;

    @Autowired
    private DataSourceService dataSourceService;

    private static DataSourceRepositoryProvider dataSourceRepositoryProvider = null;

    @Override
    public Boolean pullDataSource() {
        if (null == dataSourceRepositoryProvider) {
            dataSourceRepositoryProvider = new DataSourceRepositoryProvider(dataSourceRepositoryProperties.getUrl(),
                    dataSourceRepositoryProperties.getUsername(), dataSourceRepositoryProperties.getPassword());
        }
        DynamicRoutingDataSource ds = (DynamicRoutingDataSource) dataSource;
        Map<String, DataSourceProperty> dataSourcePropertyMap = this.dataSourceRepositoryProvider.loadDataSourceProperty();
        if (null == dataSourcePropertyMap || dataSourcePropertyMap.size() == 0){
            return true;
        }
        Map<String, DataSource> dataSourceMap = ds.getCurrentDataSources();
        // 判断需要添加的数据源连接是否存在，存在则不初始化连接
        dataSourcePropertyMap.keySet().forEach(key -> {
            if (!dataSourceMap.containsKey(key)){
                DataSource dataSource = dataSourceCreator.createDataSource(dataSourcePropertyMap.get(key));
                ds.addDataSource(key, dataSource);
            } else {
                log.info("DataSources " + key + " is exist!");
            }
        });
        return true;
    }

    @Override
    public Boolean removeDataSource() {
        if (null == dataSourceRepositoryProvider) {
            dataSourceRepositoryProvider = new DataSourceRepositoryProvider(dataSourceRepositoryProperties.getUrl(),
                    dataSourceRepositoryProperties.getUsername(), dataSourceRepositoryProperties.getPassword());
        }
        DynamicRoutingDataSource ds = (DynamicRoutingDataSource) dataSource;
        Map<String, DataSourceProperty> dataSourcePropertyMap = this.dataSourceRepositoryProvider.loadDataSourceProperty();
        if (null == dataSourcePropertyMap || dataSourcePropertyMap.size() == 0){
            return true;
        }
        Map<String, DataSource> dataSourceMap = ds.getCurrentDataSources();
        // 判断当前数据源连接池中是否存在多余的连接，存在则删除
        if (null != dataSourceMap) {
            List<String> keys = new ArrayList<>();
            dataSourceMap.keySet().forEach(key -> {
                if (!dataSourcePropertyMap.containsKey(key) && !"master".equalsIgnoreCase(key)){
                    log.info(key + " is not exist will be delete");
                    keys.add(key);
                }
            });
            if (keys.size() != 0) {
                keys.forEach(key -> ds.removeDataSource(key));
            }
        }
        return true;
    }

    @Override
    public Map<String, DataSource> addDataSource(DataSourceProperty dataSourceProperty) {
        return this.dataSourceService.addDataSource(dataSourceProperty);
    }

    @Override
    public Map<String, DataSource> deleteDataSource(String name) {
        return this.dataSourceService.deleteDataSource(name);
    }

    @Override
    public DataSource getDataSource(String name) {
        return this.dataSourceService.getDataSource(name);
    }

    @Override
    public Map<String, DataSource> getDataSources() {
        return this.dataSourceService.getDataSources();
    }

    @Override
    public boolean containsKey(String key) {
        return this.dataSourceService.containsKey(key);
    }

    @Override
    public DataSource getPrimaryDataSource() {
        return this.dataSourceService.getPrimaryDataSource();
    }
}
