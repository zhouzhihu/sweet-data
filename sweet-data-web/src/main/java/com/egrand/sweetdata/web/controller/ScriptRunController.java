package com.egrand.sweetdata.web.controller;

import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.web.annotation.EgdCurUser;
import com.egrand.sweetdata.web.model.EgdUser;
import com.egrand.sweetdata.web.service.ScriptService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "脚本任务运行记录管理API")
@RequestMapping("/sweetData/script/run")
@RestController
public class ScriptRunController {

    @Autowired
    ScriptService scriptService;

    /**
     * 全部启动
     *
     * @return
     */
    @ApiOperation(value = "全部启动")
    @GetMapping("/startAllScript")
    Result startAllScript(@EgdCurUser EgdUser egdUser) {
        scriptService.startAllScript(egdUser);
        return Result.ok();
    }

    /**
     * 单个启动
     *
     * @param id          根据id查询
     * @return
     */
    @ApiOperation(value = "单次启动")
    @GetMapping("/startScriptOnce")
    Result startScriptOnce(@EgdCurUser EgdUser egdUser, @RequestParam("id") String id) {
        scriptService.startScriptOnce(egdUser, id);
        return Result.ok();
    }

    /**
     * 单个启动
     *
     * @param id          根据id查询
     * @return
     */
    @ApiOperation(value = "单个启动")
    @GetMapping("/startScript")
    Result startScript(@EgdCurUser EgdUser egdUser, @RequestParam("id") String id) {
        scriptService.startScript(egdUser, id);
        return Result.ok();
    }

    /**
     * 全部停止
     *
     * @return
     */
    @ApiOperation(value = "全部停止")
    @GetMapping("/stopAllScript")
    Result stopAllScript(@EgdCurUser EgdUser egdUser) {
        scriptService.stopAllScript(egdUser);
        return Result.ok();
    }

    /**
     * 单个停止
     *
     * @param id 根据id查询
     * @return
     */
    @ApiOperation(value = "单个停止")
    @GetMapping("/stopScript")
    Result stopScript(@EgdCurUser EgdUser egdUser, @RequestParam("id") String id) {
        scriptService.stopScript(egdUser, id);
        return Result.ok();
    }
}
