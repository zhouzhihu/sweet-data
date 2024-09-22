package com.egrand.sweetdata.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.egrand.sweetdata.core.enums.ScriptTypeEnum;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.web.model.entity.Script;
import com.egrand.sweetdata.web.service.ScriptRecordService;
import com.egrand.sweetdata.web.service.ScriptService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 首页统计API
 */
@Api(tags = "首页统计API")
@RestController
@RequestMapping("/sweetData/monitor")
public class HomeController {

    @Autowired
    ScriptService scriptService;

    @Autowired
    ScriptRecordService scriptRecordService;

    /**
     * 首页监控任务统计
     *
     * @return {@link Result}
     */
    @ApiOperation(value = "首页监控任务统计")
    @PostMapping("/taskCount")
    public Result<JSONObject> taskCount() {
        Integer transTaskNum = 0;
        Integer jobTaskNum = 0;
        Integer totalTaskNum = 0;
        List<Script> list = scriptService.taskCount();
        for (int i = 0; i < list.size(); i++) {
            Script script = list.get(i);
            if (script.getScriptType() == ScriptTypeEnum.TRANS.getCode() || script.getScriptType().equals(ScriptTypeEnum.TRANS.getCode())) {
                // 统计运行的转换数量
                transTaskNum = script.getNum();
            } else if (script.getScriptType() == ScriptTypeEnum.JOB.getCode() || script.getScriptType().equals(ScriptTypeEnum.JOB.getCode())) {
                // 统计运行的作业数量
                jobTaskNum = script.getNum();
            }
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("totalTaskNum", transTaskNum + jobTaskNum);
        jsonObject.put("transTaskNum", transTaskNum);
        jsonObject.put("jobTaskNum", jobTaskNum);
        return Result.ok(jsonObject);
    }

    /**
     * 首页监控任务统计
     *
     * @return {@link Result}
     */
    @ApiOperation(value = "首页监控任务统计")
    @PostMapping("/runStatus")
    public Result<List<Map>> runStatus() {
        List<Map> map = map = scriptRecordService.get7DayScriptRunstatusForMysql();
        return Result.ok(map);
    }
}
