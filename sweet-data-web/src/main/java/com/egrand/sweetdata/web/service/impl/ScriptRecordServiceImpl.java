package com.egrand.sweetdata.web.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.web.mapper.ScriptRecordMapper;
import com.egrand.sweetdata.web.model.entity.ScriptRecord;
import com.egrand.sweetdata.web.service.ScriptRecordService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 脚本任务执行记录Service实现
 */
@Service
public class ScriptRecordServiceImpl extends ServiceImpl<ScriptRecordMapper, ScriptRecord> implements ScriptRecordService
{
    @Autowired
    ScriptRecordMapper scriptRecordMapper;

    @Override
    public PageInfo<ScriptRecord> findTransRecordList(ScriptRecord kScriptRecord, Integer page, Integer rows) {
        PageHelper.startPage(page,rows);
        List<ScriptRecord> scriptRecords = scriptRecordMapper.selectAllBySid(kScriptRecord);
        PageInfo<ScriptRecord> pageInfo = new PageInfo<>(scriptRecords);
        return pageInfo;
    }

    @Override
    public List<ScriptRecord> selectErrorList(ScriptRecord kScriptRecord) {
        return scriptRecordMapper.selectErrorList(kScriptRecord);
    }

    @Override
    public PageInfo<ScriptRecord> selectErrorList(ScriptRecord kScriptRecord, Integer page, Integer rows) {
        PageHelper.startPage(page,rows);
        List<ScriptRecord> scriptRecords = scriptRecordMapper.selectErrorList(kScriptRecord);
        PageInfo<ScriptRecord> pageInfo = new PageInfo<>(scriptRecords);
        return pageInfo;
    }

    @Override
    public List<Map> get7DayScriptRunstatusForMysql() {
        return scriptRecordMapper.get7DayScriptRunstatusForMysql();
    }
}
