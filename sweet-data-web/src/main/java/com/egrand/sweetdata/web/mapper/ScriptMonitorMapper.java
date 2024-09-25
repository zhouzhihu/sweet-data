package com.egrand.sweetdata.web.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.egrand.sweetdata.web.model.entity.ScriptMonitor;

import java.util.List;
import java.util.Map;

public interface ScriptMonitorMapper extends BaseMapper<ScriptMonitor> {

    /**
     * 根据条件查询转换监控列表
     * @param kScriptMonitor 搜索条件
     * @return
     */
    List<ScriptMonitor> selectAll(ScriptMonitor kScriptMonitor);

    /**
     * 对转换任务执行结果统计
     * @return
     */
    Map countTrans();

    /**
     * 根据脚本任务获取监控信息
     * @param id 脚本任务ID
     * @return
     */
    ScriptMonitor selectBySid(String id);

}
