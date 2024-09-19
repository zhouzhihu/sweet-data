package com.egrand.sweetdata.core.repository;

import org.pentaho.di.cluster.ClusterSchema;
import org.pentaho.di.cluster.SlaveServer;
import org.pentaho.di.core.ProgressMonitorListener;
import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.core.exception.KettleException;
import org.pentaho.di.core.util.Utils;
import org.pentaho.di.job.JobMeta;
import org.pentaho.di.partition.PartitionSchema;
import org.pentaho.di.repository.ObjectId;
import org.pentaho.di.repository.RepositoryElementInterface;
import org.pentaho.di.repository.RepositoryOperation;
import org.pentaho.di.repository.kdr.KettleDatabaseRepository;
import org.pentaho.di.trans.TransMeta;

public class CustomKettleDatabaseRepository extends KettleDatabaseRepository {

    public CustomKettleDatabaseRepository() {
        super();
        metaStore = null;
    }

    public void save(RepositoryElementInterface repositoryElement, String versionComment) throws KettleException {
        save(repositoryElement, versionComment, null);
    }

    public void save(RepositoryElementInterface repositoryElement, String versionComment,
                     ProgressMonitorListener monitor, boolean overwrite) throws KettleException {
        save(repositoryElement, versionComment, monitor, null, false, overwrite);
    }

    public synchronized void save(RepositoryElementInterface repositoryElement, String versionComment,
                                  ProgressMonitorListener monitor, ObjectId parentId, boolean used, boolean overwrite) throws KettleException {

        try {
            lockRepository();

            if (!Utils.isEmpty(versionComment)) {
                insertLogEntry(versionComment);
            }

            switch (repositoryElement.getRepositoryElementType()) {
                case JOB:
                    this.getSecurityProvider().validateAction(RepositoryOperation.MODIFY_JOB);
                    jobDelegate.saveJob((JobMeta) repositoryElement, versionComment, monitor, overwrite);
                    break;
                case TRANSFORMATION:
                    this.getSecurityProvider().validateAction(RepositoryOperation.MODIFY_TRANSFORMATION);
                    transDelegate.saveTransformation((TransMeta) repositoryElement, versionComment, monitor, overwrite);
                    break;
                case DATABASE:
                    this.getSecurityProvider().validateAction(RepositoryOperation.MODIFY_DATABASE);
                    databaseDelegate.saveDatabaseMeta((DatabaseMeta) repositoryElement);
                    break;
                case SLAVE_SERVER:
                    this.getSecurityProvider().validateAction(RepositoryOperation.MODIFY_SLAVE_SERVER);
                    slaveServerDelegate.saveSlaveServer((SlaveServer) repositoryElement, parentId, used, overwrite);
                    break;
                case CLUSTER_SCHEMA:
                    this.getSecurityProvider().validateAction(RepositoryOperation.MODIFY_CLUSTER_SCHEMA);
                    clusterSchemaDelegate.saveClusterSchema(
                            (ClusterSchema) repositoryElement, versionComment, parentId, used, overwrite);
                    break;
                case PARTITION_SCHEMA:
                    this.getSecurityProvider().validateAction(RepositoryOperation.MODIFY_PARTITION_SCHEMA);
                    partitionSchemaDelegate.savePartitionSchema(
                            (PartitionSchema) repositoryElement, parentId, used, overwrite);
                    break;
                default:
                    throw new KettleException("We can't save the element with type ["
                            + repositoryElement.getRepositoryElementType() + "] in the repository");
            }

            // Automatically commit changes to these elements.
            //
            commit();
        } finally {
            unlockRepository();
        }
    }

}
