package com.egrand.sweetdata.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.page.PageParams;
import com.egrand.sweetdata.core.web.EgdCurUser;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.DataMetricRuleSaveDTO;
import com.egrand.sweetdata.web.model.dto.DataMetricRuleUpdateDTO;
import com.egrand.sweetdata.web.model.entity.DataMetricRule;
import com.egrand.sweetdata.web.service.DataMetricRuleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "指标模型规则库")
@RequestMapping("/sweetData/dataMetricRule")
@RestController
public class DataMetricRuleController {

    @Autowired
    private DataMetricRuleService dataMetricRuleService;

    @ApiOperation(value = "保存实体", notes = "保存实体")
    @ResponseBody
    @PostMapping
    public Result<DataMetricRule> save(@EgdCurUser EgdUser egdUser,
                                       @RequestBody @Validated DataMetricRuleSaveDTO dataMetricRuleSaveDTO) {
        return Result.ok(this.dataMetricRuleService.save(egdUser, dataMetricRuleSaveDTO));
    }

    @ApiOperation(value = "根据ID更新数据", notes = "根据ID更新数据")
    @ResponseBody
    @PutMapping("/{id}")
    public Result<Boolean> update(@EgdCurUser EgdUser egdUser, @PathVariable Long id,
                                  @RequestBody @Validated DataMetricRuleUpdateDTO dataMetricRuleUpdateDTO){
        return Result.ok(this.dataMetricRuleService.update(egdUser, id, dataMetricRuleUpdateDTO));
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
        return Result.ok(this.dataMetricRuleService.delete(egdUser, ids));
    }

    @ApiOperation(value = "获取所有列表数据", notes = "获取所有列表数据")
    @GetMapping(value = "/list")
    public Result<List<DataMetricRule>> list(@EgdCurUser EgdUser egdUser){
        return Result.ok(this.dataMetricRuleService.list(egdUser));
    }

    @ApiOperation(value = "获取分页数据", notes = "获取分页数据")
    @PostMapping(value = "/page")
    public Result<IPage> page(@EgdCurUser EgdUser egdUser,
                              @RequestParam(value = "categoryId", required = false) Long categoryId,
                              @RequestBody @Validated PageParams pageParams) {
        return Result.ok(this.dataMetricRuleService.page(egdUser, pageParams.toPage(), categoryId));
    }
}
