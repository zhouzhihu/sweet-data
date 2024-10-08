package com.egrand.sweetdata.kettle.server.repository.pool;

import org.apache.commons.pool2.KeyedPooledObjectFactory;
import org.apache.commons.pool2.impl.GenericKeyedObjectPool;
import org.apache.commons.pool2.impl.GenericKeyedObjectPoolConfig;


public class RepositoryObjectPool extends GenericKeyedObjectPool<String, RepositoryObject> {
    public RepositoryObjectPool(KeyedPooledObjectFactory<String, RepositoryObject> factory) {
        super(factory);
    }

    public RepositoryObjectPool(KeyedPooledObjectFactory<String, RepositoryObject> factory, GenericKeyedObjectPoolConfig config) {
        super(factory, config);
    }
}
