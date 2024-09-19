package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.web.model.entity.ScriptRecord;
import com.github.pagehelper.PageInfo;
import java.util.List;
import java.util.Map;

public interface ScriptRecordService extends IService<ScriptRecord> {
    PageInfo<ScriptRecord> findTransRecordList(ScriptRecord ScriptRecord, Integer page, Integer rows);

    List<ScriptRecord> selectErrorList(ScriptRecord ScriptRecord);

    PageInfo<ScriptRecord> selectErrorList(ScriptRecord ScriptRecord, Integer page, Integer rows);

    List<Map> get7DayScriptRunstatusForMysql();

}
