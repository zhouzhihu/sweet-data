package com.egrand.sweetdata.web.controller;

import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.web.EgdCurUser;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.ProjectSaveDTO;
import com.egrand.sweetdata.web.model.dto.ProjectUpdateDTO;
import com.egrand.sweetdata.web.model.entity.Project;
import com.egrand.sweetdata.web.service.ProjectService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "项目管理API")
@RequestMapping("/sweetData/project")
@RestController
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @ApiOperation(value = "保存实体", notes = "保存实体")
    @ResponseBody
    @PostMapping
    public Result<Project> save(@EgdCurUser EgdUser egdUser, @RequestBody @Validated ProjectSaveDTO projectSaveDTO) {
        return Result.ok(this.projectService.save(egdUser, projectSaveDTO));
    }

    @ApiOperation(value = "根据ID更新数据", notes = "根据ID更新数据")
    @ResponseBody
    @PutMapping("/{id}")
    public Result<Boolean> update(@EgdCurUser EgdUser egdUser, String id, @RequestBody @Validated ProjectUpdateDTO projectUpdateDTO){
        return Result.ok(this.projectService.update(egdUser, id, projectUpdateDTO));
    }
}
