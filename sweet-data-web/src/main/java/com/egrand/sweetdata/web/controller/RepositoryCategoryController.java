package com.egrand.sweetdata.web.controller;

import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.provider.repository.dto.RepositoryCategoryOperateDTO;
import com.egrand.sweetdata.core.provider.repository.dto.RepositoryCategoryBaseDTO;
import com.egrand.sweetdata.web.service.RepositoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Api(tags = "资源库目录管理API")
@RestController
@RequestMapping("/sweetData/repository/category")
public class RepositoryCategoryController {

    @Autowired
    private RepositoryService repositoryService;

    @ApiOperation(value = "查询资源库目录树")
    @GetMapping("/listByRepId")
    public Result<List<TreeDTO<String>>> findCategoryByRepId(@RequestParam("repId") String repId) throws Exception {
        return Result.ok(repositoryService.findCategoryByRepId(repId));
    }

    @ApiOperation(value = "添加目录")
    @PostMapping("/add")
    public Result<Boolean> add(@RequestBody RepositoryCategoryOperateDTO repositoryCategoryOperateDTO) throws Exception {
        return Result.ok(repositoryService.addCategory(repositoryCategoryOperateDTO));
    }

    @ApiOperation(value = "通过id删除资源库目录")
    @PostMapping("/delete")
    public Result<Boolean> delete(@RequestBody RepositoryCategoryBaseDTO repositoryCategoryBaseDTO) throws Exception {
        return Result.ok(repositoryService.deleteCategory(repositoryCategoryBaseDTO));
    }

    @ApiOperation(value = "更新资源库目录")
    @PostMapping("/update")
    public Result update(@RequestBody RepositoryCategoryOperateDTO repositoryCategoryOperateDTO) throws Exception {
        // 修改
        repositoryService.updateCategory(repositoryCategoryOperateDTO);
        return Result.ok();
    }
}
