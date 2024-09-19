package com.egrand.sweetdata.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.web.service.RepositoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资源库目录管理
 */
@RestController
@RequestMapping("dataCollection/repository/category")
@Api(tags = "资源库目录管理")
public class RepositoryCategoryController {

    @Autowired
    private RepositoryService repositoryService;

    /**
     * @param repId
     * @return
     */
    @ApiOperation(value = "查询资源库目录树")
    @GetMapping("/findDiCateryByRep")
    public Result findDiCateryByRep(@RequestParam("repId") String repId) throws Exception {
        // 查询
        return Result.ok(repositoryService.findDiCateryByRep(repId));
    }

    /**
     * 添加目录
     *
     * @param json
     * @return 添加结果
     */
    @ApiOperation(value = "添加目录")
    @PostMapping("/add")
    public Result add(@RequestBody JSONObject json) throws Exception {
        return repositoryService.addCategory(json);
    }

    /**
     * 删除资源库目录并删除存在oracle的数据
     *
     * @param dirId
     * @param repId
     * @return {@link Result}
     */
    @ApiOperation(value = "通过id删除资源库目录")
    @GetMapping("/delete")
    public Result delete(@RequestParam("dirId") String dirId, String repId) throws Exception {
        return repositoryService.deleteCategory(dirId, repId);
    }

    /**
     * 更新资源库目录
     *
     * @param jsonObject
     * @return {@link Result}
     */
    @ApiOperation(value = "更新资源库目录")
    @PostMapping("/update")
    public Result update(@RequestBody JSONObject jsonObject) throws Exception {
        // 修改
        repositoryService.updateCategory(jsonObject);
        return Result.ok();
    }
}
