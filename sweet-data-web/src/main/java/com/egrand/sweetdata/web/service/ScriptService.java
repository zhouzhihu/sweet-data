package com.egrand.sweetdata.web.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.web.model.entity.Script;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface ScriptService extends IService<Script> {

    PageInfo<Script> findScriptListByPage(Script script, Integer page, Integer rows);

    //String checkCatch(String repId, String tjId, String type, JSONObject para, Integer isStart) throws KettleException;

    void addKettleTaskD(String repId, String tjId, String type, JSONObject para, Integer isStart) throws Exception;

    void startAllScript();

    void startScript(String id, boolean executeOnce);

    void startCollectionTask(Script kScript);

    void stopAllScript();

    void stopScript(String id);

    Script getById(String id);

    List<Script> taskCount();
}
