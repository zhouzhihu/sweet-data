package com.egrand.sweetdata.api.controller;

import com.egrand.sweetapi.core.model.ApiInfo;
import com.egrand.sweetdata.api.model.dto.ApiSaveDTO;
import com.egrand.sweetdata.api.model.entity.ApiScript;
import com.egrand.sweetdata.api.service.ApiScriptService;
import com.egrand.sweetdata.api.service.ApiService;
import com.egrand.sweetdata.core.interceptor.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Api 前端控制器
 */
@Api(value = "API管理", tags = "API管理")
@Validated
@RestController
@RequestMapping("/sweetData/api")
public class ApiController {

    @Autowired
    private ApiService targetService;

    @Autowired
    private ApiScriptService apiScriptService;

    @ApiOperation(value = "保存实体", notes = "保存实体")
    @ResponseBody
    @PostMapping
    public Result<com.egrand.sweetdata.api.model.entity.Api> save(@RequestBody @Validated ApiSaveDTO apiSaveDTO) {
        return Result.ok(this.targetService.save(apiSaveDTO));
    }

    @ApiOperation(value = "批量删除数据", notes = "批量删除数据")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "ids",
            value = "主键id，多个用逗号隔开",
            required = true,
            dataType = "array",
            paramType = "form")
    })
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") List<Long> ids) {
        return Result.ok(this.targetService.delete(ids));
    }

    @ApiOperation(value = "加载API信息", notes = "加载API信息")
    @ResponseBody
    @GetMapping("/list/{type}")
    public Result<List<com.egrand.sweetdata.api.model.entity.Api>> getApiInfo(@PathVariable String type) {
        return Result.ok(this.targetService.listByType(type));
    }

    @ApiOperation(value = "根据ID查找子API数据", notes = "根据ID查找子API数据")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", paramType = "form")
    })
    @ResponseBody
    @GetMapping("/children")
    public Result<List<com.egrand.sweetdata.api.model.entity.Api>> listByParentId(@RequestParam(value = "id", required = false) Long id) {
        return Result.ok(this.targetService.listByParentId(id));
    }

    @ApiOperation(value = "加载API信息", notes = "加载API信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", required = true, value = "实体ID", paramType = "path")
    })
    @ResponseBody
    @GetMapping("/{id}/info")
    public Result<ApiInfo> getApiInfo(@PathVariable Long id) {
        return Result.ok(this.targetService.getApiInfo(id, false));
    }

    @ApiOperation(value = "加载API执行脚本", notes = "加载API执行脚本")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", required = true, value = "实体ID", paramType = "path")
    })
    @ResponseBody
    @GetMapping("/{id}/script")
    public Result<ApiScript> getScript(@PathVariable Long id) {
        return Result.ok(this.apiScriptService.loadByApiId(id));
    }

    @ApiOperation(value = "更新/保存API执行脚本", notes = "更新/保存API执行脚本")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", required = true, value = "实体ID", paramType = "path")
    })
    @ResponseBody
    @PostMapping("/{id}/script")
    public Result<Boolean> updateScript(@PathVariable Long id, @RequestBody String script) {
        return Result.ok(this.apiScriptService.saveOrUpdate(id, script));
    }

    @ApiOperation(value = "移动API", notes = "移动API")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", required = true, value = "实体ID", paramType = "path")
    })
    @ResponseBody
    @PostMapping("/{id}/move")
    public Result<Boolean> move(@PathVariable Long id, @RequestParam(value = "groupId") Long groupId) {
        return Result.ok(this.targetService.move(id, groupId));
    }
}
