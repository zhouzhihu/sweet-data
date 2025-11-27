package com.egrand.sweetdata.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.page.PageParams;
import com.egrand.sweetdata.core.provider.script.vo.DiScriptVO;
import com.egrand.sweetdata.core.web.EgdCurUser;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.DataMetricIndicatorSaveDTO;
import com.egrand.sweetdata.web.model.dto.DataMetricIndicatorUpdateDTO;
import com.egrand.sweetdata.web.model.entity.DataMetricIndicator;
import com.egrand.sweetdata.web.service.DataMetricIndicatorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "指标模型指标库")
@RequestMapping("/sweetData/dataMetricIndicator")
@RestController
public class DataMetricIndicatorController {

    @Autowired
    private DataMetricIndicatorService dataMetricIndicatorService;

    @ApiOperation(value = "保存实体", notes = "保存实体")
    @ResponseBody
    @PostMapping
    public Result<DataMetricIndicator> save(@EgdCurUser EgdUser egdUser,
                                            @RequestBody @Validated DataMetricIndicatorSaveDTO dataMetricIndicatorSaveDTO) {
        return Result.ok(this.dataMetricIndicatorService.save(egdUser, dataMetricIndicatorSaveDTO));
    }

    @ApiOperation(value = "根据ID更新数据", notes = "根据ID更新数据")
    @ResponseBody
    @PutMapping("/{id}")
    public Result<Boolean> update(@EgdCurUser EgdUser egdUser, @PathVariable Long id,
                                  @RequestBody @Validated DataMetricIndicatorUpdateDTO dataMetricIndicatorUpdateDTO){
        return Result.ok(this.dataMetricIndicatorService.update(egdUser, id, dataMetricIndicatorUpdateDTO));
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
    public Result<Boolean> delete(@EgdCurUser EgdUser egdUser, @RequestParam("ids") List<Long> ids) {
        return Result.ok(this.dataMetricIndicatorService.delete(egdUser, ids));
    }

    @ApiOperation(value = "获取所有列表数据", notes = "获取所有列表数据")
    @GetMapping(value = "/list")
    public Result<List<DataMetricIndicator>> list(@EgdCurUser EgdUser egdUser){
        return Result.ok(this.dataMetricIndicatorService.list(egdUser));
    }

    @ApiOperation(value = "获取分页数据", notes = "获取分页数据")
    @PostMapping(value = "/page")
    public Result<IPage> page(@EgdCurUser EgdUser egdUser,
                              @RequestParam(value = "categoryId", required = false) Long categoryId,
                              @RequestBody @Validated PageParams pageParams) {
        return Result.ok(this.dataMetricIndicatorService.page(egdUser, pageParams.toPage(), categoryId));
    }

    @ApiOperation(value = "根据指标ID生成kettle校验脚本", notes = "根据指标ID生成kettle校验脚本")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @PostMapping("/{id}/generate/indicator")
    public Result<DiScriptVO> generateIndicatorScript(@EgdCurUser EgdUser egdUser, @PathVariable Long id) {
        return Result.ok(this.dataMetricIndicatorService.indicatorScript(egdUser, id));
    }

    @ApiOperation(value = "根据指标ID运行校验脚本", notes = "根据指标ID运行校验脚本")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @PostMapping("/{id}/run")
    public Result<Boolean> runIndicatorScript(@EgdCurUser EgdUser egdUser, @PathVariable Long id) {
        return Result.ok(this.dataMetricIndicatorService.runIndicatorScript(egdUser, id));
    }
}
