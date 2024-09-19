package com.egrand.sweetdata.web.mapper;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.egrand.sweetdata.web.model.entity.ScriptRecord;

import java.util.List;
import java.util.Map;

public interface ScriptRecordMapper extends BaseMapper<ScriptRecord> {
    List<ScriptRecord> selectAllBySid(ScriptRecord kScriptRecord);

    List<ScriptRecord> selectErrorList(ScriptRecord kScriptRecord);

    List<Map> get7DayScriptRunstatusForMysql();

    JSON get7DayScriptRunstatusForOracle();

}
