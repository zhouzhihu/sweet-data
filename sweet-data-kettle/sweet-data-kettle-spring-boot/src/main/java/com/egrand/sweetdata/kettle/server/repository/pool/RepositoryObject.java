package com.egrand.sweetdata.kettle.server.repository.pool;

import org.pentaho.di.repository.AbstractRepository;

public class RepositoryObject {
    private AbstractRepository repository;

    private boolean isActive;

    public AbstractRepository getRepository() {
        return repository;
    }

    public void setRepository(AbstractRepository repository) {
        this.repository = repository;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public void destroy(){

    }

    public RepositoryObject(AbstractRepository repository) {
        this.repository = repository;
    }

    public RepositoryObject() {}
}
