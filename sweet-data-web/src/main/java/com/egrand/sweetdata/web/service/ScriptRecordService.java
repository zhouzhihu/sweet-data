package com.egrand.sweetdata.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.egrand.sweetdata.web.model.entity.ScriptRecord;
import com.github.pagehelper.PageInfo;
import java.util.List;
import java.util.Map;

/**
 * 脚本任务执行记录Service
 */
public interface ScriptRecordService extends IService<ScriptRecord> {
    /**
     * 获取脚本任务执行记录分页
     * @param ScriptRecord 搜索条件
     * @param page 页码
     * @param rows 每页显示行数
     * @return
     */
    PageInfo<ScriptRecord> findTransRecordList(ScriptRecord ScriptRecord, Integer page, Integer rows);

    /**
     * 获取脚本任务错误执行记录
     * @param ScriptRecord
     * @return
     */
    List<ScriptRecord> selectErrorList(ScriptRecord ScriptRecord);

    /**
     * 获取脚本任务错误执行记录分页
     * @param ScriptRecord 搜索条件
     * @param page 页码
     * @param rows 每页显示行数
     * @return
     */
    PageInfo<ScriptRecord> selectErrorList(ScriptRecord ScriptRecord, Integer page, Integer rows);

    /**
     * 获取7天脚本任务运行状态
     * @return
     */
    List<Map> get7DayScriptRunstatusForMysql();

}
