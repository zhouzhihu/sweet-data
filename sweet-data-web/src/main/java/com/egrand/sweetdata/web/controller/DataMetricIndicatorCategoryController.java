package com.egrand.sweetdata.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.page.PageParams;
import com.egrand.sweetdata.core.web.EgdCurUser;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.DataMetricIndicatorCategorySaveDTO;
import com.egrand.sweetdata.web.model.dto.DataMetricIndicatorCategoryUpdateDTO;
import com.egrand.sweetdata.web.model.entity.DataMetricIndicatorCategory;
import com.egrand.sweetdata.web.model.vo.DataMetricIndicatorCategoryVO;
import com.egrand.sweetdata.web.service.DataMetricIndicatorCategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "指标模型指标库分类API")
@RequestMapping("/sweetData/dataMetricIndicatorCategory")
@RestController
public class DataMetricIndicatorCategoryController {

    @Autowired
    private DataMetricIndicatorCategoryService dataMetricIndicatorCategoryService;

    @ApiOperation(value = "保存实体", notes = "保存实体")
    @ResponseBody
    @PostMapping
    public Result<DataMetricIndicatorCategory> save(@EgdCurUser EgdUser egdUser, @RequestBody @Validated DataMetricIndicatorCategorySaveDTO dataMetricIndicatorCategorySaveDTO) {
        return Result.ok(this.dataMetricIndicatorCategoryService.save(egdUser, dataMetricIndicatorCategorySaveDTO));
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
    public Result<DataMetricIndicatorCategory> get(@EgdCurUser EgdUser egdUser, @PathVariable String id) {
        DataMetricIndicatorCategory entity = this.dataMetricIndicatorCategoryService.getById(id);
        if(null == entity)
            return Result.error("您查询的实体不存在！");
        return Result.ok(entity);
    }

    @ApiOperation(value = "根据ID更新数据", notes = "根据ID更新数据")
    @ResponseBody
    @PutMapping("/{id}")
    public Result<Boolean> update(@EgdCurUser EgdUser egdUser, @PathVariable String id, @RequestBody @Validated DataMetricIndicatorCategoryUpdateDTO dataMetricIndicatorCategoryUpdateDTO){
        return Result.ok(this.dataMetricIndicatorCategoryService.update(egdUser, id, dataMetricIndicatorCategoryUpdateDTO));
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
        return Result.ok(this.dataMetricIndicatorCategoryService.delete(egdUser, ids));
    }

    @ApiOperation(value = "获取所有列表数据", notes = "获取所有列表数据")
    @GetMapping(value = "/list")
    public Result<List<DataMetricIndicatorCategory>> list(@EgdCurUser EgdUser egdUser){
        return Result.ok(this.dataMetricIndicatorCategoryService.list(egdUser));
    }

    @ApiOperation(value = "获取子分类列表", notes = "获取子分类列表")
    @GetMapping(value = "/{id}/children")
    public Result<List<DataMetricIndicatorCategoryVO>> listChildren(@EgdCurUser EgdUser egdUser, @PathVariable Long id){
        return Result.ok(this.dataMetricIndicatorCategoryService.listChildren(egdUser, id));
    }

    @ApiOperation(value = "获取分页数据", notes = "获取分页数据")
    @PostMapping(value = "/{id}/page")
    public Result<IPage> page(@EgdCurUser EgdUser egdUser, @PathVariable Long id, @RequestBody @Validated PageParams pageParams){
        return Result.ok(this.dataMetricIndicatorCategoryService.page(egdUser, pageParams.toPage(), id));
    }
}
