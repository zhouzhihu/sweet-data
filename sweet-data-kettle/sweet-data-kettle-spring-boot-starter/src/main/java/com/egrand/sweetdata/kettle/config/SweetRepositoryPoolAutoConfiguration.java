package com.egrand.sweetdata.kettle.config;

import com.egrand.sweetdata.kettle.server.properties.SweetRepositoryPoolProperties;
import com.egrand.sweetdata.kettle.server.repository.pool.RepositoryObjectFactory;
import com.egrand.sweetdata.kettle.server.repository.pool.RepositoryObjectPool;
import org.apache.commons.pool2.impl.GenericKeyedObjectPoolConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;

public class SweetRepositoryPoolAutoConfiguration {

    @Autowired
    private SweetRepositoryPoolProperties sweetRepositoryPoolProperties;

    @Bean
    protected RepositoryObjectPool repositoryObjectPool() {
        RepositoryObjectFactory repositoryFactory = new RepositoryObjectFactory();

        GenericKeyedObjectPoolConfig config = new GenericKeyedObjectPoolConfig();
        config.setMaxIdlePerKey(sweetRepositoryPoolProperties.getMaxIdle());
        config.setMaxTotalPerKey(sweetRepositoryPoolProperties.getMaxTotal());
        config.setMinIdlePerKey(sweetRepositoryPoolProperties.getMinIdle());
        config.setBlockWhenExhausted(true);

        config.setMaxWaitMillis(1000);
        //一定要关闭jmx，不然springboot启动会报已经注册了某个jmx的错误
        config.setJmxEnabled(false);

        return new RepositoryObjectPool(repositoryFactory, config);
    }
}
