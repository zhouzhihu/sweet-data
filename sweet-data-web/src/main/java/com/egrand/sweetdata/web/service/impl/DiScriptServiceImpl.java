package com.egrand.sweetdata.web.service.impl;

import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.provider.script.ScriptProviderService;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptMoveDTO;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptSaveDTO;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptUpdateDTO;
import com.egrand.sweetdata.web.service.DiScriptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 资源库脚本Service实现
 */
@Service
public class DiScriptServiceImpl implements DiScriptService {

    @Autowired
    private ScriptProviderService scriptProviderService;

    @Override
    public String add(DiScriptSaveDTO diScriptSaveDTO) throws Exception {
        return this.scriptProviderService.add(diScriptSaveDTO);
    }

    @Override
    public void update(DiScriptUpdateDTO diScriptUpdateDTO) throws Exception {
        this.scriptProviderService.update(diScriptUpdateDTO);
    }

    @Override
    public Boolean move(DiScriptMoveDTO diScriptMoveDTO) throws Exception {
        return this.scriptProviderService.move(diScriptMoveDTO);
    }

    @Override
    public void delete(String repId, String id, String type) throws Exception {
        this.scriptProviderService.delete(repId, id, type);
    }

    @Override
    public List<TreeDTO<String>> findDiScriptByCategoryId(String repId, String categoryId) {
        return this.scriptProviderService.findDiScriptByCategoryId(repId, categoryId);
    }
}
