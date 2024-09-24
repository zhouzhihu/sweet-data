package com.egrand.sweetdata.web.controller;

import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.page.QueryHelper;
import com.egrand.sweetdata.core.utils.FileUtil;
import com.egrand.sweetdata.web.model.entity.ScriptMonitor;
import com.egrand.sweetdata.web.model.entity.ScriptRecord;
import com.egrand.sweetdata.web.service.ScriptMonitorService;
import com.egrand.sweetdata.web.service.ScriptRecordService;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Api(tags = "脚本任务执行监控管理API")
@RequestMapping("/sweetData/script/monitor")
@RestController
public class ScriptMonitorController {

    @Autowired
    ScriptMonitorService scriptMonitorService;
    @Autowired
    ScriptRecordService scriptRecordService;

    /**
     * 根据条件查询转换监控列表
     *
     * @param req
     * @return
     */
    @ApiOperation(value = "根据条件查询转换监控列表")
    @PostMapping("/findScriptMonitorListByPage")
    Result<PageInfo<ScriptMonitor>> findTransMonitorListByPage(@RequestBody QueryHelper<ScriptMonitor> req) {
        PageInfo<ScriptMonitor> kScriptMonitors = scriptMonitorService.findListByPage(req.getQuery(), req.getPage(), req.getRows());
        return Result.ok(kScriptMonitors);
    }

    /**
     * 查询转换id查询转换执行记录
     *
     * @param req 根据转换id查询
     * @return {@link Result}
     */
    @ApiOperation(value = "查询转换监控明细")
    @PostMapping("/findScriptRecordList")
    Result<PageInfo<ScriptRecord>> findTransRecordList(@RequestBody QueryHelper<ScriptRecord> req) {
        PageInfo<ScriptRecord> KScriptRecord = scriptRecordService.findTransRecordList(req.getQuery(), req.getPage(), req.getRows());
        return Result.ok(KScriptRecord);
    }

    /**
     * 查看转换执行记录明细
     *
     * @param transRecordId 根据转换记录id查询
     * @return {@link Result}
     */
    @ApiOperation(value = "查看转换执行记录明细")
    @GetMapping("/viewSriptRecordDetail")
    Result<String> viewTransRecordDetail(@RequestParam("transRecordId") String transRecordId) {
        ScriptRecord record = scriptRecordService.getById(transRecordId);
        String logContent = "";
        try {
            logContent = FileUtil.readFileToString(new File(record.getLogFilePath()), "UTF-8");
        } catch (IOException e) {
            e.printStackTrace();
        }
        return Result.ok(logContent.replace("\r\n", "<br/>"));
    }

    /**
     * 下载转换执行记录明细
     *
     * @param transRecordId 根据转换记录id查询
     */
    @ApiOperation(value = "下载转换执行记录明细")
    @GetMapping("/downloadTransRecord")
    public void downloadTransRecord(HttpServletResponse response, String transRecordId) {
        // 查询文件路径
        ScriptRecord record = scriptRecordService.getById(transRecordId);
        FileUtil.downloadFile(response, record.getLogFilePath());
    }

    /**
     * 对转换任务执行结果统计
     *
     * @return {@link Result}
     */
    @ApiOperation(value = "对转换任务执行结果统计")
    @GetMapping("/countTrans")
    public Result<Map> countTrans() {
        return Result.ok(scriptMonitorService.countTrans());
    }

    @GetMapping("/findErrorRecordList")
    Result<Object> findErrorRecordList(@RequestParam(value = "categoryId", required = false) String categoryId) {
        ScriptRecord kScriptRecord = new ScriptRecord();
        if (categoryId != null && categoryId != "") {
            kScriptRecord.setCategoryId(categoryId);
        }
        List<ScriptRecord> kScriptRecords = scriptRecordService.selectErrorList(kScriptRecord);
        return Result.ok(kScriptRecords);
    }

    @ApiOperation(value = "获取错误转换记录（分页）")
    @PostMapping("/findErrorRecordListByPage")
    Result<Object> findErrorRecordListByPage(@RequestBody QueryHelper<ScriptRecord> req) {
        PageInfo<ScriptRecord> kScriptMonitors = scriptRecordService.selectErrorList(req.getQuery(), req.getPage(), req.getRows());
        return Result.ok(kScriptMonitors);
    }
}
