package com.egrand.sweetdata.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.web.EgdCurUser;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.PageParams;
import com.egrand.sweetdata.web.model.dto.RuleSaveDTO;
import com.egrand.sweetdata.web.model.dto.RuleUpdateDTO;
import com.egrand.sweetdata.web.model.entity.Rule;
import com.egrand.sweetdata.web.model.vo.RuleVO;
import com.egrand.sweetdata.web.service.RuleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "规则API")
@RequestMapping("/sweetData/rule")
@RestController
public class RuleController {

    @Autowired
    private RuleService ruleService;

    @ApiOperation(value = "保存实体", notes = "保存实体")
    @ResponseBody
    @PostMapping
    public Result<Rule> save(@EgdCurUser EgdUser egdUser, @RequestBody @Validated RuleSaveDTO ruleSaveDTO) {
        return Result.ok(this.ruleService.save(egdUser, ruleSaveDTO));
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
    public Result<RuleVO> get(@EgdCurUser EgdUser egdUser, @PathVariable String id) {
        RuleVO ruleVO = this.ruleService.getById(egdUser, id);
        if(null == ruleVO)
            return Result.error("您查询的实体不存在！");
        return Result.ok(ruleVO);
    }

    @ApiOperation(value = "根据ID更新数据", notes = "根据ID更新数据")
    @ResponseBody
    @PutMapping("/{id}")
    public Result<Boolean> update(@EgdCurUser EgdUser egdUser, @PathVariable String id, @RequestBody @Validated RuleUpdateDTO ruleUpdateDTO){
        return Result.ok(this.ruleService.update(egdUser, id, ruleUpdateDTO));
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
        return Result.ok(this.ruleService.delete(egdUser, ids));
    }

    @ApiOperation(value = "获取所有列表数据", notes = "获取所有列表数据")
    @GetMapping(value = "/list")
    public Result<List<Rule>> list(@EgdCurUser EgdUser egdUser){
        return Result.ok(this.ruleService.list(egdUser));
    }

    @ApiOperation(value = "根据规则类型ID和规则类型获取规则", notes = "根据规则类型ID和规则类型获取规则")
    @GetMapping(value = "/list/category")
    public Result<List<RuleVO>> listByCategoryId(@EgdCurUser EgdUser egdUser, @RequestParam("ids") List<String> ids, @RequestParam("ruleType") String ruleType){
        return Result.ok(this.ruleService.listByCategoryId(egdUser, ids, ruleType));
    }

    @ApiOperation(value = "获取分页数据", notes = "获取分页数据")
    @PostMapping(value = "/page")
    public Result<IPage> page(@EgdCurUser EgdUser egdUser,
                              @RequestParam(value = "categoryId", required = false, defaultValue = "") String categoryId,
                              @RequestBody @Validated PageParams pageParams) {
        return Result.ok(this.ruleService.page(egdUser, pageParams.toPage(), categoryId));
    }
}
