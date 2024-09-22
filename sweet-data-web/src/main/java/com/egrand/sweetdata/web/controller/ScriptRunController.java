package com.egrand.sweetdata.web.controller;

import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.web.service.ScriptService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 脚本管理
 */
@Api(tags = "脚本运行管理")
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
    Result startAllScript() {
        scriptService.startAllScript();
        return Result.ok();
    }

    /**
     * 单个启动
     *
     * @param id          根据id查询
     * @param executeOnce 是否立即执行 true 立即执行，false 不立即执行
     * @return
     */
    @ApiOperation(value = "单个启动")
    @GetMapping("/startScript")
    Result startScript(@RequestParam("id") String id,
                       @RequestParam(value = "executeOnce", required = false, defaultValue = "false") boolean executeOnce) {
        scriptService.startScript(id, executeOnce);
        return Result.ok();
    }

    /**
     * 全部停止
     *
     * @return
     */
    @ApiOperation(value = "全部停止")
    @GetMapping("/stopAllScript")
    Result stopAllScript() {
        scriptService.stopAllScript();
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
    Result stopScript(@RequestParam("id") String id) {
        scriptService.stopScript(id);
        return Result.ok();
    }
}
