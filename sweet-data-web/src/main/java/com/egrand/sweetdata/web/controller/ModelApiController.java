package com.egrand.sweetdata.web.controller;

import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.web.EgdCurUser;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.dto.ModelApiSaveDTO;
import com.egrand.sweetdata.web.model.vo.ModelApiVO;
import com.egrand.sweetdata.web.service.ModelApiService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "模型API接口")
@RequestMapping("/sweetData/modelApi")
@RestController
public class ModelApiController {

    @Autowired
    private ModelApiService modelApiService;

    @ApiOperation(value = "保存实体", notes = "保存实体")
    @ResponseBody
    @PostMapping
    public Result<ModelApiVO> save(@EgdCurUser EgdUser egdUser,
                                   @RequestBody @Validated ModelApiSaveDTO modelApiSaveDTO) {
        return Result.ok(this.modelApiService.save(egdUser, modelApiSaveDTO));
    }

    @ApiOperation(value = "根据ID获取模型API", notes = "根据ID获取模型API")
    @ResponseBody
    @GetMapping("/{apiId}")
    public Result<ModelApiVO> loadByApiId(@EgdCurUser EgdUser egdUser, @PathVariable Long apiId){
        return Result.ok(this.modelApiService.loadByApiId(egdUser, apiId));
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
        return Result.ok(this.modelApiService.delete(egdUser, apiIds));
    }
}
