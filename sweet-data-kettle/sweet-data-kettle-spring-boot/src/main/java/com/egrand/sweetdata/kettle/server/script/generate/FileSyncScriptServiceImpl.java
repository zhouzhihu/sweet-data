package com.egrand.sweetdata.kettle.server.script.generate;

import com.egrand.sweetdata.core.enums.ModelTypeEnum;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptGenerationDTO;
import com.egrand.sweetdata.kettle.server.script.SyncScriptService;
import org.pentaho.di.trans.TransMeta;

public class FileSyncScriptServiceImpl implements SyncScriptService {

    @Override
    public TransMeta generate(DiScriptGenerationDTO diScriptGenerationDTO) throws Exception {
        return null;
    }

    @Override
    public Boolean isMatch(String type) {
        return ModelTypeEnum.FILE.getCode().equalsIgnoreCase(type);
    }
}
