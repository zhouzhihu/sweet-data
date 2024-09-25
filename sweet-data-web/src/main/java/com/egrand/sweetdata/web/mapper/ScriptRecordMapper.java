package com.egrand.sweetdata.web.mapper;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.egrand.sweetdata.web.model.entity.ScriptRecord;

import java.util.List;
import java.util.Map;

public interface ScriptRecordMapper extends BaseMapper<ScriptRecord> {

    /**
     * 查询转换监控明细
     * @param kScriptRecord 搜索条件
     * @return
     */
    List<ScriptRecord> selectAllBySid(ScriptRecord kScriptRecord);

    /**
     * 查询转换监控错误明细
     * @param kScriptRecord 搜索条件
     * @return
     */
    List<ScriptRecord> selectErrorList(ScriptRecord kScriptRecord);

    /**
     * 获取7天脚本任务运行状态
     * @return
     */
    List<Map> get7DayScriptRunstatusForMysql();

}
