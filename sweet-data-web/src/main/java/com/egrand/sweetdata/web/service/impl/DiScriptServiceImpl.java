package com.egrand.sweetdata.web.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.provider.script.ScriptProviderService;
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
    public Result add(JSONObject json) throws Exception {
        return this.scriptProviderService.add(json);
    }

    @Override
    public void delete(String repId, String id, String type) throws Exception {
        this.scriptProviderService.delete(repId, id, type);
    }

    @Override
    public void update(JSONObject jsonObject) throws Exception {
        this.scriptProviderService.update(jsonObject);
    }

    @Override
    public Result moveScript(JSONObject json) throws Exception {
        return this.scriptProviderService.moveScript(json);
    }

    @Override
    public List<TreeDTO<String>> findDiScriptByCatagoryId(String id, String repId, Integer pageNum, Integer pageSize) {
        return this.scriptProviderService.findDiScriptByCatagoryId(id, repId, pageNum, pageSize);
    }
}
