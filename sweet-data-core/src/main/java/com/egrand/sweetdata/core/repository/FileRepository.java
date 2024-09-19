package com.egrand.sweetdata.core.repository;

import com.egrand.sweetdata.core.repository.entity.SweetRepository;
import org.pentaho.di.repository.AbstractRepository;

public class FileRepository implements RepositoryFactory {

    @Override
    public AbstractRepository buildRepository(SweetRepository repository) {
        return RepositoryUtil.createConnection(repository);
    }
}
