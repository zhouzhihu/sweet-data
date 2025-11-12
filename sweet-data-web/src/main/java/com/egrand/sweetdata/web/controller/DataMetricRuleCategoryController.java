package com.egrand.sweetdata.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.page.PageParams;
import com.egrand.sweetdata.core.web.EgdCurUser;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.DataMetricRuleCategorySaveDTO;
import com.egrand.sweetdata.web.model.dto.DataMetricRuleCategoryUpdateDTO;
import com.egrand.sweetdata.web.model.entity.DataMetricRuleCategory;
import com.egrand.sweetdata.web.model.vo.DataMetricRuleCategoryVO;
import com.egrand.sweetdata.web.service.DataMetricRuleCategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "指标模型规则库分类API")
@RequestMapping("/sweetData/dataMetricRuleCategory")
@RestController
public class DataMetricRuleCategoryController {

    @Autowired
    private DataMetricRuleCategoryService dataMetricRuleCategoryService;

    @ApiOperation(value = "保存实体", notes = "保存实体")
    @ResponseBody
    @PostMapping
    public Result<DataMetricRuleCategory> save(@EgdCurUser EgdUser egdUser, @RequestBody @Validated DataMetricRuleCategorySaveDTO dataMetricRuleCategorySaveDTO) {
        return Result.ok(this.dataMetricRuleCategoryService.save(egdUser, dataMetricRuleCategorySaveDTO));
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
    public Result<DataMetricRuleCategory> get(@EgdCurUser EgdUser egdUser, @PathVariable String id) {
        DataMetricRuleCategory entity = this.dataMetricRuleCategoryService.getById(id);
        if(null == entity)
            return Result.error("您查询的实体不存在！");
        return Result.ok(entity);
    }

    @ApiOperation(value = "根据ID更新数据", notes = "根据ID更新数据")
    @ResponseBody
    @PutMapping("/{id}")
    public Result<Boolean> update(@EgdCurUser EgdUser egdUser, @PathVariable String id, @RequestBody @Validated DataMetricRuleCategoryUpdateDTO dataMetricRuleCategoryUpdateDTO){
        return Result.ok(this.dataMetricRuleCategoryService.update(egdUser, id, dataMetricRuleCategoryUpdateDTO));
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
        return Result.ok(this.dataMetricRuleCategoryService.delete(egdUser, ids));
    }

    @ApiOperation(value = "获取所有列表数据", notes = "获取所有列表数据")
    @GetMapping(value = "/list")
    public Result<List<DataMetricRuleCategory>> list(@EgdCurUser EgdUser egdUser){
        return Result.ok(this.dataMetricRuleCategoryService.list(egdUser));
    }

    @ApiOperation(value = "获取子分类列表", notes = "获取子分类列表")
    @GetMapping(value = "/{id}/children")
    public Result<List<DataMetricRuleCategoryVO>> listChildren(@EgdCurUser EgdUser egdUser, @PathVariable Long id){
        return Result.ok(this.dataMetricRuleCategoryService.listChildren(egdUser, id));
    }

    @ApiOperation(value = "获取分页数据", notes = "获取分页数据")
    @PostMapping(value = "/{id}/page")
    public Result<IPage> page(@EgdCurUser EgdUser egdUser, @PathVariable Long id, @RequestBody @Validated PageParams pageParams){
        return Result.ok(this.dataMetricRuleCategoryService.page(egdUser, pageParams.toPage(), id));
    }
}
