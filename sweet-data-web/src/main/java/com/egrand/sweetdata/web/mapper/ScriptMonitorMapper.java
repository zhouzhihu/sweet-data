package com.egrand.sweetdata.web.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.egrand.sweetdata.web.model.entity.ScriptMonitor;

import java.util.List;
import java.util.Map;

public interface ScriptMonitorMapper extends BaseMapper<ScriptMonitor> {
    List<ScriptMonitor> selectAll(ScriptMonitor kScriptMonitor);
    Map countTrans();
    ScriptMonitor selectBySid(String id);

}
