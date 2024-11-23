package com.egrand.sweetdata.web.controller;

import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.web.EgdCurUser;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.ProjectApiCategorySaveDTO;
import com.egrand.sweetdata.web.model.dto.ProjectApiCategoryUpdateDTO;
import com.egrand.sweetdata.web.model.vo.ProjectApiCategoryVO;
import com.egrand.sweetdata.web.service.ProjectApiCategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Api(tags = "项目API分类")
@RequestMapping("/sweetData/projectApiCategory")
@RestController
public class ProjectApiCategoryController {

    @Autowired
    private ProjectApiCategoryService projectApiCategoryService;

    @ApiOperation(value = "保存实体", notes = "保存实体")
    @ResponseBody
    @PostMapping
    public Result<ProjectApiCategoryVO> save(@EgdCurUser EgdUser egdUser,
                                           @RequestBody @Validated ProjectApiCategorySaveDTO projectApiCategorySaveDTO) {
        return Result.ok(this.projectApiCategoryService.save(egdUser, projectApiCategorySaveDTO));
    }

    @ApiOperation(value = "根据ID更新数据", notes = "根据ID更新数据")
    @ResponseBody
    @PutMapping("/{apiId}")
    public Result<Boolean> update(@EgdCurUser EgdUser egdUser, @PathVariable Long apiId,
                                  @RequestBody @Validated ProjectApiCategoryUpdateDTO projectApiCategoryUpdateDTO){
        return Result.ok(this.projectApiCategoryService.update(egdUser, apiId, projectApiCategoryUpdateDTO));
    }

    @ApiOperation(value = "批量删除数据", notes = "批量删除数据")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "apiIds",
            value = "主键id，多个用逗号隔开",
            required = true,
            dataType = "array",
            paramType = "form")
    })
    @DeleteMapping
    public Result<Boolean> delete(@EgdCurUser EgdUser egdUser, @RequestParam("apiIds") List<Long> apiIds) {
        return Result.ok(this.projectApiCategoryService.delete(egdUser, apiIds));
    }

    @ApiOperation(value = "获取项目下子分类列表", notes = "获取项目下子分类列表")
    @GetMapping(value = "/{projectId}/children")
    public Result<List<ProjectApiCategoryVO>> listChildren(@EgdCurUser EgdUser egdUser, @PathVariable String projectId){
        return Result.ok(this.projectApiCategoryService.listChildren(egdUser, projectId));
    }
}
