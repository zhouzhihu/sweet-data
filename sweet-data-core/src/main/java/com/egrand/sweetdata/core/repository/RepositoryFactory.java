package com.egrand.sweetdata.core.repository;

import com.egrand.sweetdata.core.repository.entity.SweetRepository;
import org.pentaho.di.repository.AbstractRepository;

public interface RepositoryFactory {
    AbstractRepository buildRepository(SweetRepository lRepository);
}
