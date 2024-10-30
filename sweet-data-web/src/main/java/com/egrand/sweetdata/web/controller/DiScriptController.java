package com.egrand.sweetdata.web.controller;

import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptMoveDTO;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptSaveDTO;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptUpdateDTO;
import com.egrand.sweetdata.web.service.DiScriptService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "资源库脚本管理API")
@RequestMapping("/sweetData/discript")
@RestController
public class DiScriptController {

    @Autowired
    private DiScriptService diScriptService;

    @ApiOperation(value = "添加脚本")
    @PostMapping("/add")
    public Result<String> add(@RequestBody DiScriptSaveDTO diScriptSaveDTO) throws Exception {
        return Result.ok(diScriptService.add(diScriptSaveDTO));
    }

    @ApiOperation(value = "更新资源库脚本")
    @PutMapping("/update")
    public Result update(@RequestBody DiScriptUpdateDTO diScriptUpdateDTO) throws Exception {
        diScriptService.update(diScriptUpdateDTO);
        return Result.ok();
    }

    @ApiOperation(value = "移动资源库目录下的脚本到其他目录")
    @PostMapping("/move")
    public Result<Boolean> moveScript(@RequestBody DiScriptMoveDTO diScriptMoveDTO) throws Exception {
        return Result.ok(diScriptService.move(diScriptMoveDTO));
    }

    @ApiOperation(value = "通过id删除资源库脚本")
    @DeleteMapping("/delete")
    public Result delete(@RequestParam("repId") String repId, @RequestParam("id") String id, @RequestParam("type") String type) throws Exception {
        diScriptService.delete(repId, id, type);
        return Result.ok();
    }

    @ApiOperation(value = "查询资源库目录下的脚本")
    @GetMapping("/findDiScriptById")
    public Result findDiScriptByCategoryId(@RequestParam("repId") String repId, @RequestParam("categoryId") String categoryId) {
        List<TreeDTO<String>> subdirectories = diScriptService.findDiScriptByCategoryId(repId, categoryId);
        return Result.ok(subdirectories, subdirectories == null ? 0 : subdirectories.size());
    }
}
