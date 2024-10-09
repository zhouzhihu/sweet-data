package com.egrand.sweetdata.web.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.egrand.sweetdata.core.enums.GlobalStatusEnum;
import com.egrand.sweetdata.core.enums.RunStatusEnum;
import com.egrand.sweetdata.core.provider.execute.enums.RunTypeEnum;
import com.egrand.sweetdata.core.provider.execute.enums.ScriptTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.page.QueryHelper;
import com.egrand.sweetdata.core.utils.FileUtil;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.kettle.server.properties.SweetKettleProperties;
import com.egrand.sweetdata.web.annotation.EgdCurUser;
import com.egrand.sweetdata.web.model.EgdUser;
import com.egrand.sweetdata.web.model.entity.Script;
import com.egrand.sweetdata.web.model.entity.ScriptMonitor;
import com.egrand.sweetdata.web.model.entity.ScriptRecord;
import com.egrand.sweetdata.web.service.ScriptMonitorService;
import com.egrand.sweetdata.web.service.ScriptRecordService;
import com.egrand.sweetdata.web.service.ScriptService;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.Enumeration;
import java.util.List;

@Api(tags = "脚本任务管理API")
@RequestMapping("/sweetData/script")
@RestController
public class ScriptController {

    @Autowired
    ScriptService scriptService;

    @Autowired
    ScriptMonitorService scriptMonitorService;

    @Autowired
    ScriptRecordService scriptRecordService;

    @Autowired
    SweetKettleProperties sweetKettleProperties;

    /**
     * 添加转换
     *
     * @return
     */
    @ApiOperation(value = "添加转换")
    @PostMapping("/add")
    Result add(@EgdCurUser EgdUser egdUser, HttpServletRequest request) {
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        List<MultipartFile> files = multipartRequest.getFiles("transFile");
        Enumeration enumeration = request.getParameterNames();
        JSONObject json = new JSONObject();
        while (enumeration.hasMoreElements()) {
            String paramName = enumeration.nextElement().toString();
            String ParamValue = request.getParameter(paramName);
            json.put(paramName, ParamValue);
        }
        Script script = JSON.toJavaObject(json, Script.class);
        script.setId(StringUtil.generateUniqueId());
        script.setScriptStatus(RunStatusEnum.STOP.getCode());
        script.setAddTime(new Date());
        script.setAddUser(egdUser.getId());
        script.setEditTime(new Date());
        script.setEditUser(egdUser.getId());
        // 保存上传文件
        if (RunTypeEnum.FILE.getCode().equals(script.getExecuteType())) {
            if (files == null || files.size() == 0) {
                throw new SweetMessageException(GlobalStatusEnum.ERROR_PARAM, "上传文件不能为空");
            }
            //获取文件后缀
            String fileName = files.get(0).getOriginalFilename();
            if (fileName.endsWith("ktr")) {
                script.setScriptType(ScriptTypeEnum.TRANS.getCode());
            } else if (fileName.endsWith("kjb")) {
                script.setScriptType(ScriptTypeEnum.JOB.getCode());
            }
            script.setScriptPath(FileUtil.uploadFile(files.get(0), sweetKettleProperties.uploadPath));
        }
        scriptService.save(script);
        return Result.ok();
    }

    /**
     * 通过id删除转换
     *
     * @param id 要删除的数据的id
     * @return
     */
    @ApiOperation(value = "通过id删除转换")
    @DeleteMapping("/delete")
    Result delete(@RequestParam("id") String id) {
        boolean result = scriptService.removeById(id);
        if (result) {
            //删除监控记录
            QueryWrapper<ScriptMonitor> kScriptMonitorQueryWrapper = new QueryWrapper<>();
            kScriptMonitorQueryWrapper.eq("MONITOR_SCRIPT_ID", id);
            scriptMonitorService.remove(kScriptMonitorQueryWrapper);
            //删除执行记录
            QueryWrapper<ScriptRecord> kScriptRecordQueryWrapper = new QueryWrapper<>();
            kScriptRecordQueryWrapper.eq("RECORD_SCRIPT_ID", id);
            scriptRecordService.remove(kScriptRecordQueryWrapper);
        }
        if (!result) {
            return Result.error("9999", "删除失败");
        }
        return Result.ok();
    }

    /**
     * 批量删除转换
     *
     * @param ids 要删除数据的{@link List}集
     * @return
     */
    @ApiOperation(value = "批量删除转换")
    @DeleteMapping("/deleteBatch")
    Result deleteBatch(@RequestBody List<String> ids) {
        boolean result = scriptService.removeByIds(ids);
        if (!result) {
            return Result.error("9999", "删除失败");
        }
        return Result.ok();
    }

    /**
     * 更新转换
     *
     * @param script
     * @return
     */
    @ApiOperation(value = "更新转换")
    @PutMapping("/update")
    Result update(@EgdCurUser EgdUser egdUser, @RequestBody Script script) {
        script.setEditTime(new Date());
        script.setEditUser(egdUser.getId());
        boolean result = scriptService.updateById(script);
        if (!result) {
            return Result.error("9999", "更新失败");
        }
        return Result.ok();
    }

    @GetMapping("getScriptList")
    @ApiOperation("获取所有脚本（分页）")
    Result<Page<Script>> getScriptList(
            @ApiParam(value = "页数", required = false) @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @ApiParam(value = "条数", required = false) @RequestParam(value = "rows", required = false, defaultValue = "10") Integer rows,
            @ApiParam(value = "分类id", required = false) @RequestParam(value = "categoryId", required = false) Integer categoryId) {
        Page<Script> scriptPage = scriptService.page(new Page<>(page, rows));
        return Result.ok(scriptPage);
    }

    /**
     * 根据条件查询转换列表
     *
     * @param kScriptQueryHelper
     * @return
     */
    @ApiOperation(value = "根据条件查询转换列表")
    @PostMapping("/findScriptListByPage")
    Result<PageInfo<Script>> findScriptListByPage(@RequestBody QueryHelper<Script> kScriptQueryHelper) {
        return Result.ok(scriptService.findScriptListByPage(kScriptQueryHelper.getQuery(), kScriptQueryHelper.getPage(), kScriptQueryHelper.getRows()));
    }

    /**
     * 查询转换明细
     *
     * @param id 根据id查询
     * @return
     */
    @ApiOperation(value = "查询转换明细")
    @GetMapping("/getScriptDetail")
    Result<Script> getScriptDetail(@RequestParam("id") String id) {
        Script script = scriptService.getById(id);
        return Result.ok(script);
    }

}
