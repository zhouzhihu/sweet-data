package com.egrand.sweetdata.core.repository.pool;

import com.egrand.sweetdata.core.repository.DataBaseRepository;
import com.egrand.sweetdata.core.repository.FileRepository;
import com.egrand.sweetdata.core.repository.entity.SweetRepository;
import com.egrand.sweetdata.core.repository.service.SweetRepositoryService;
import com.egrand.sweetdata.core.utils.SpringContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.pool2.KeyedPooledObjectFactory;
import org.apache.commons.pool2.PooledObject;
import org.apache.commons.pool2.impl.DefaultPooledObject;
import org.pentaho.di.repository.AbstractRepository;

@Slf4j
public class RepositoryObjectFactory implements KeyedPooledObjectFactory<String, RepositoryObject> {
    @Override
    public PooledObject<RepositoryObject> makeObject(String key) throws Exception {
        SweetRepositoryService sweetRepositoryService = SpringContextHolder.getBean(SweetRepositoryService.class);
        SweetRepository repositoryDetail = sweetRepositoryService.loadById(String.valueOf(key));
        AbstractRepository repository = null;
        switch (repositoryDetail.getRepType()){
            case "dbRep":
                repository = new DataBaseRepository().buildRepository(repositoryDetail);
                break;
            case "fileRep":
                repository = new FileRepository().buildRepository(repositoryDetail);
                break;
            default:
        }
        if (repository == null){
            return null;
        }
        return new DefaultPooledObject<>(new RepositoryObject(repository));
    }

    @Override
    public void destroyObject(String str, PooledObject<RepositoryObject> pooledObject) throws Exception {

    }

    @Override
    public boolean validateObject(String str, PooledObject<RepositoryObject> pooledObject) {
        return false;
    }

    @Override
    public void activateObject(String str, PooledObject<RepositoryObject> pooledObject) throws Exception {

    }

    @Override
    public void passivateObject(String str, PooledObject<RepositoryObject> pooledObject) throws Exception {

    }
}
