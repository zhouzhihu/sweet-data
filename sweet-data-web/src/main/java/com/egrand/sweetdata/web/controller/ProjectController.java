package com.egrand.sweetdata.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.web.EgdCurUser;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.PageParams;
import com.egrand.sweetdata.web.model.dto.ProjectSaveDTO;
import com.egrand.sweetdata.web.model.dto.ProjectUpdateDTO;
import com.egrand.sweetdata.web.model.entity.Project;
import com.egrand.sweetdata.web.model.entity.Repository;
import com.egrand.sweetdata.web.model.vo.ProjectCategoryVO;
import com.egrand.sweetdata.web.model.vo.ProjectDatabaseVO;
import com.egrand.sweetdata.web.service.ModelService;
import com.egrand.sweetdata.web.service.ProjectCategoryService;
import com.egrand.sweetdata.web.service.ProjectService;
import com.egrand.sweetdata.web.service.RepositoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "项目管理API")
@RequestMapping("/sweetData/project")
@RestController
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private ProjectCategoryService projectCategoryService;

    @Autowired
    private ModelService modelService;

    @ApiOperation(value = "保存实体", notes = "保存实体")
    @ResponseBody
    @PostMapping
    public Result<Project> save(@EgdCurUser EgdUser egdUser, @RequestBody @Validated ProjectSaveDTO projectSaveDTO) {
        return Result.ok(this.projectService.save(egdUser, projectSaveDTO));
    }

    @ApiOperation(value = "根据ID查找数据", notes = "根据ID查找数据")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @GetMapping("/{id}")
    public Result<Project> get(@EgdCurUser EgdUser egdUser, @PathVariable String id) {
        Project entity = this.projectService.getById(id);
        if(null == entity)
            return Result.error("您查询的实体不存在！");
        return Result.ok(entity);
    }

    @ApiOperation(value = "根据ID更新数据", notes = "根据ID更新数据")
    @ResponseBody
    @PutMapping("/{id}")
    public Result<Boolean> update(@EgdCurUser EgdUser egdUser, @PathVariable String id, @RequestBody @Validated ProjectUpdateDTO projectUpdateDTO){
        return Result.ok(this.projectService.update(egdUser, id, projectUpdateDTO));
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
    public Result<Boolean> delete(@EgdCurUser EgdUser egdUser, @RequestParam("ids") List<String> ids) {
        return Result.ok(this.projectService.delete(egdUser, ids));
    }

    @ApiOperation(value = "获取所有列表数据", notes = "获取所有列表数据")
    @GetMapping(value = "/list")
    public Result<List<Project>> list(@EgdCurUser EgdUser egdUser){
        return Result.ok(this.projectService.list(egdUser));
    }

    @ApiOperation(value = "添加数据连接", notes = "添加数据连接")
    @GetMapping(value = "/{id}/database/{databaseId}/add")
    public Result<Boolean> addDatabase(@EgdCurUser EgdUser egdUser, @PathVariable String id, @PathVariable String databaseId) {
        return Result.ok(this.projectService.addDatabase(egdUser, id, databaseId));
    }

    @ApiOperation(value = "删除数据连接", notes = "删除数据连接")
    @GetMapping(value = "/{id}/database/{databaseId}/remove")
    public Result<Boolean> removeDatabase(@EgdCurUser EgdUser egdUser, @PathVariable String id, @PathVariable String databaseId) {
        return Result.ok(this.projectService.removeDatabase(egdUser, id, databaseId));
    }

    @ApiOperation(value = "获取项目关联的数据连接", notes = "获取项目关联的数据连接")
    @GetMapping(value = "/{id}/database")
    public Result<List<ProjectDatabaseVO>> listDatabase(@EgdCurUser EgdUser egdUser, @PathVariable String id){
        return Result.ok(this.projectService.listDatabase(egdUser, id));
    }

    @ApiOperation(value = "获取项目关联的资源库", notes = "获取项目关联的资源库")
    @GetMapping(value = "/{id}/repository")
    public Result<List<Repository>> listRepository(@EgdCurUser EgdUser egdUser, @PathVariable String id){
        return Result.ok(this.repositoryService.getProjectRepository(egdUser, id));
    }

    @ApiOperation(value = "获取项目第一层子分类列表", notes = "获取项目第一层子分类列表")
    @GetMapping(value = "/{id}/category")
    public Result<List<ProjectCategoryVO>> listChildren(@EgdCurUser EgdUser egdUser, @PathVariable String id){
        return Result.ok(this.projectCategoryService.listFirstLevelByProject(egdUser, id));
    }

    @ApiOperation(value = "获取项目第一层分类分页", notes = "获取项目第一层分类分页")
    @PostMapping(value = "/{id}/category/page")
    public Result<IPage> listChildrenPage(@EgdCurUser EgdUser egdUser, @PathVariable String id,
                                          @RequestBody @Validated PageParams pageParams){
        return Result.ok(this.projectCategoryService.listFirstLevelPageByProject(egdUser, pageParams.toPage(), id));
    }

    @ApiOperation(value = "获取项目数据模型分页", notes = "获取项目数据模型分页")
    @PostMapping(value = "/{id}/model/page")
    public Result<IPage> listModelPage(@EgdCurUser EgdUser egdUser, @PathVariable String id,
                                          @RequestBody @Validated PageParams pageParams){
        return Result.ok(this.modelService.getPageByProject(egdUser, pageParams.toPage(), id));
    }
}
