package com.egrand.sweetdata.kettle.server.script.generate;

import cn.hutool.json.JSONObject;
import com.egrand.sweetdata.core.enums.ModelTypeEnum;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptGenerationDTO;
import com.egrand.sweetdata.kettle.server.script.SyncScriptService;
import org.pentaho.di.base.AbstractMeta;
import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.repository.AbstractRepository;
import org.pentaho.di.repository.RepositoryDirectoryInterface;
import org.pentaho.di.trans.TransMeta;

import java.util.List;

public class InterfaceSyncScriptServiceImpl implements SyncScriptService {

    @Override
    public AbstractMeta generate(AbstractRepository abstractRepository, RepositoryDirectoryInterface directory, DatabaseMeta platformDatabaseMeta,
                                 DatabaseMeta sourceDatabaseMeta,
                                 DatabaseMeta targetDatabaseMeta, DiScriptGenerationDTO diScriptGenerationDTO) throws Exception {
        return null;
    }

    @Override
    public Boolean isMatch(String type, String updateMethod, Boolean syncIncrementData, Boolean syncModifyData, Boolean syncDeleteData, Boolean splitPage) {
        return ModelTypeEnum.INTERFACE.getCode().equalsIgnoreCase(type);
    }

    @Override
    public JSONObject getScriptExtendedSetting() {
        return null;
    }
}
