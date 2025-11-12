package com.egrand.sweetdata.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.egrand.sweetapi.core.model.PageResult;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.provider.script.vo.DiScriptVO;
import com.egrand.sweetdata.core.web.EgdCurUser;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.core.page.PageParams;
import com.egrand.sweetdata.web.model.RepositoryUrlInfo;
import com.egrand.sweetdata.web.model.dto.*;
import com.egrand.sweetdata.web.model.entity.*;
import com.egrand.sweetdata.web.model.vo.ModelVO;
import com.egrand.sweetdata.web.model.vo.ModelValidatePolicyVO;
import com.egrand.sweetdata.web.service.*;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Api(tags = "数据模型API")
@RequestMapping("/sweetData/model")
@RestController
public class ModelController {

    @Autowired
    private ModelService modelService;

    @Autowired
    private ModelDLLService modelDLLService;

    @Autowired
    private ModelScriptService modelScriptService;

    @Autowired
    private ModelDataService modelDataService;

    @Autowired
    private ModelUpdatePolicyService modelUpdatePolicyService;

    @Autowired
    private ModelValidatePolicyService modelValidatePolicyService;

    @Autowired
    private ModelMetaDataService modelMetaDataService;

    @Autowired
    private ModelMetaDataRuleService modelMetaDataRuleService;

    @ApiOperation(value = "保存实体", notes = "保存实体")
    @ResponseBody
    @PostMapping
    public Result<Model> save(@EgdCurUser EgdUser egdUser, @RequestBody @Validated ModelSaveDTO modelSaveDTO) {
        return Result.ok(this.modelService.save(egdUser, modelSaveDTO));
    }

    @ApiOperation(value = "批量保存实体", notes = "批量保存实体")
    @ResponseBody
    @PostMapping("/batchSave")
    public Result<List<Model>> batchSave(@EgdCurUser EgdUser egdUser, @RequestBody @Validated List<ModelSaveDTO> modelSaveDTOList) {
        return Result.ok(this.modelService.save(egdUser, modelSaveDTOList));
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
    public Result<ModelVO> get(@EgdCurUser EgdUser egdUser, @PathVariable Long id) {
        ModelVO modelVO = this.modelService.getById(egdUser, id);
        if(null == modelVO)
            return Result.error("您查询的实体不存在！");
        return Result.ok(modelVO);
    }

    @ApiOperation(value = "根据ID更新数据", notes = "根据ID更新数据")
    @ResponseBody
    @PutMapping("/{id}")
    public Result<Boolean> update(@EgdCurUser EgdUser egdUser, @PathVariable Long id, @RequestBody @Validated ModelUpdateDTO modelUpdateDTO){
        return Result.ok(this.modelService.update(egdUser, id, modelUpdateDTO));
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
        return Result.ok(this.modelService.delete(egdUser, ids));
    }

    @ApiOperation(value = "根据项目分类获取数据模型分页数据", notes = "根据项目分类获取数据模型分页数据")
    @PostMapping(value = "/category/{categoryId}/page")
    public Result<IPage> page(@EgdCurUser EgdUser egdUser, @PathVariable Long categoryId, @RequestBody @Validated PageParams pageParams){
        return Result.ok(this.modelService.getPageByCategory(egdUser, pageParams.toPage(), categoryId));
    }

    @ApiOperation(value = "根据项目分类获取数据模型列表数据", notes = "根据项目分类获取数据模型列表数据")
    @PostMapping(value = "/category/{categoryId}/list")
    public Result<List<Model>> listByCategory(@EgdCurUser EgdUser egdUser, @PathVariable Long categoryId){
        return Result.ok(this.modelService.listByCategory(egdUser, categoryId));
    }

    @ApiOperation(value = "根据模型ID查找模型结构数据", notes = "根据模型ID查找模型结构数据")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @GetMapping("/{id}/modelMetaData")
    public Result<List<ModelMetaData>> listModelMetaData(@EgdCurUser EgdUser egdUser, @PathVariable Long id) {
        return Result.ok(this.modelMetaDataService.listByModelId(egdUser, id));
    }

    @ApiOperation(value = "根据模型ID查找模型结构及规则数据", notes = "根据模型ID查找模型结构及规则数据")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @GetMapping("/{id}/modelMetaDataRule")
    public Result<List<ModelMetaData>> listModelMetaDataRule(@EgdCurUser EgdUser egdUser, @PathVariable Long id,
                                                             @RequestParam(value = "ruleType", defaultValue = ModelMetaDataRule.RULE_TYPE_CHECK) String ruleType) {
        return Result.ok(this.modelMetaDataService.listRuleByModelId(egdUser, id, ruleType));
    }

    @ApiOperation(value = "获取模型创建表DDL", notes = "获取模型创建表DDL")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @GetMapping("/{id}/ddl")
    public Result<String> getCreateTableDDL(@EgdCurUser EgdUser egdUser, @PathVariable Long id) {
        return Result.ok(this.modelDLLService.getCreateTableDDL(egdUser, id));
    }

    @ApiOperation(value = "执行创建表模型DDL", notes = "执行创建表模型DDL")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @PostMapping("/{id}/createDDL")
    public Result<Boolean> executeCreateDDL(@EgdCurUser EgdUser egdUser, @PathVariable Long id, @RequestBody String ddl) {
        return Result.ok(this.modelDLLService.executeCreateDDL(egdUser, id, ddl));
    }

    @ApiOperation(value = "预览模型数据列表", notes = "预览模型数据列表")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @GetMapping("/{id}/list")
    public Result<List<Map<String, Object>>> listModelData(@EgdCurUser EgdUser egdUser, @PathVariable Long id) {
        return Result.ok(this.modelDataService.listModelData(egdUser, id));
    }

    @ApiOperation(value = "预览模型数据分页", notes = "预览模型数据分页")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @PostMapping("/{id}/page")
    public Result<PageResult> getModelDataPage(@EgdCurUser EgdUser egdUser, @PathVariable Long id,
                                               @RequestBody @Validated PageParams pageParams) {
        return Result.ok(this.modelDataService.getModelDataPage(egdUser, id, pageParams));
    }

    @ApiOperation(value = "获取模型源数据待同步数据量", notes = "获取模型源数据待同步数据量")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @GetMapping("/{id}/source/rowCount")
    public Result<Integer> getModelSourceDataRows(@EgdCurUser EgdUser egdUser, @PathVariable Long id) {
        return Result.ok(this.modelDataService.getModelSourceDataRows(egdUser, id));
    }

    @ApiOperation(value = "运行接口模型脚本获取列名", notes = "运行接口模型脚本获取列名")
    @ResponseBody
    @PostMapping("/runScript")
    public Result<List<String>> runScript(@EgdCurUser EgdUser egdUser, @RequestBody @Validated ModelInterfaceRunDTO modelInterfaceRunDTO) {
        return Result.ok(this.modelService.runScript(egdUser, modelInterfaceRunDTO));
    }

    @ApiOperation(value = "根据模型ID运行接口模型脚本获取列名", notes = "根据模型ID运行接口模型脚本获取列名")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @PostMapping("/{id}/runScript")
    public Result<List<String>> runScript(@EgdCurUser EgdUser egdUser, @PathVariable Long id) {
        return Result.ok(this.modelService.runScript(egdUser, id));
    }

    @ApiOperation(value = "根据模型ID运行脚本", notes = "根据模型ID运行脚本")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @PostMapping("/{id}/runScriptResult")
    public Result runScript(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> parameters) {
        return this.modelService.runScript(id, parameters);
    }

    @ApiOperation(value = "获取模型运行状态", notes = "获取模型运行状态")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @GetMapping("/{id}/modelScript")
    public Result<Script> getModelScript(@EgdCurUser EgdUser egdUser, @PathVariable Long id,
                                         @RequestParam(value = "scriptType", defaultValue = Script.MODEL_SCRIPT_TYPE_UPDATE) String scriptType) {
        return Result.ok(this.modelScriptService.getModelScript(egdUser, id, scriptType));
    }

    @ApiOperation(value = "运行数据模型", notes = "运行数据模型")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @PostMapping("/{id}/modelScript/run")
    public Result<Boolean> runModelScript(@EgdCurUser EgdUser egdUser, @PathVariable Long id,
                                          @RequestParam(value = "scriptType", defaultValue = Script.MODEL_SCRIPT_TYPE_UPDATE) String scriptType) {
        return Result.ok(this.modelScriptService.runModelScript(egdUser, id, scriptType));
    }

    @ApiOperation(value = "获取模型运行情况", notes = "获取模型运行情况")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @GetMapping("/{id}/modelScript/monitor")
    public Result<ScriptMonitor> getModelScriptMonitor(@EgdCurUser EgdUser egdUser, @PathVariable Long id,
                                                       @RequestParam(value = "scriptType", defaultValue = Script.MODEL_SCRIPT_TYPE_UPDATE) String scriptType) {
        return Result.ok(this.modelScriptService.getModelScriptMonitor(egdUser, id, scriptType));
    }

    @ApiOperation(value = "获取模型运行情况记录", notes = "获取模型运行情况记录")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @PostMapping("/{id}/modelScript/monitorRecord")
    public Result<IPage> getPageByScriptId(@EgdCurUser EgdUser egdUser, @PathVariable Long id,
                                           @RequestParam(value = "scriptType", defaultValue = Script.MODEL_SCRIPT_TYPE_UPDATE) String scriptType,
                                           @RequestBody @Validated PageParams pageParams) {
        return Result.ok(this.modelScriptService.getPageByScriptId(egdUser, id, pageParams.toPage(), scriptType));
    }

    @ApiOperation(value = "获取模型更新策略", notes = "获取模型更新策略")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @GetMapping("/{id}/updatePolicy")
    public Result<ModelUpdatePolicy> getModelUpdatePolicy(@EgdCurUser EgdUser egdUser, @PathVariable Long id) {
        return Result.ok(this.modelUpdatePolicyService.getModelUpdatePolicy(egdUser, id));
    }

    @ApiOperation(value = "更新模型更新策略", notes = "更新模型更新策略")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @PostMapping("/{id}/updatePolicy/update")
    public Result<Boolean> updateModelUpdatePolicy(@EgdCurUser EgdUser egdUser, @PathVariable Long id,
                                                      @RequestBody @Validated ModelUpdatePolicyUpdateDTO modelUpdatePolicyUpdateDTO) {
        return Result.ok(this.modelUpdatePolicyService.updateModelUpdatePolicy(egdUser, id, modelUpdatePolicyUpdateDTO));
    }

    @ApiOperation(value = "获取模型校验策略", notes = "获取模型校验策略")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @GetMapping("/{id}/validatePolicy")
    public Result<ModelValidatePolicyVO> getModelValidatePolicy(@EgdCurUser EgdUser egdUser, @PathVariable Long id) {
        return Result.ok(this.modelValidatePolicyService.getModelValidatePolicy(egdUser, id));
    }

    @ApiOperation(value = "保存或更新模型校验策略", notes = "保存或更新模型校验策略")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @PostMapping("/{id}/validatePolicy")
    public Result<Boolean> saveOrUpdateModelValidatePolicy(@EgdCurUser EgdUser egdUser, @PathVariable Long id,
                                                   @RequestBody @Validated ModelValidatePolicySaveDTO modelValidatePolicySaveDTO) {
        return Result.ok(this.modelValidatePolicyService.saveOrUpdateModelValidatePolicy(egdUser, id, modelValidatePolicySaveDTO));
    }

    @ApiOperation(value = "保存或更新模型列绑定规则", notes = "保存或更新模型列绑定规则")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @PostMapping("/{id}/modelColumnRule")
    public Result<Boolean> saveModelColumnRule(@EgdCurUser EgdUser egdUser, @PathVariable Long id,
                                                           @RequestBody List<ModelMetaDataRuleSaveDTO> modelMetaDataRuleSaveDTOList) {
        return Result.ok(this.modelMetaDataRuleService.saveModelColumnRule(egdUser, id, modelMetaDataRuleSaveDTOList));
    }

    @ApiOperation(value = "删除模型列绑定规则", notes = "删除模型列绑定规则")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @PostMapping("/modelColumnRule/{id}")
    public Result<Boolean> removeModelColumnRule(@EgdCurUser EgdUser egdUser, @PathVariable String id) {
        return Result.ok(this.modelMetaDataRuleService.removeModelColumnRule(egdUser, id));
    }

    @ApiOperation(value = "根据模型ID生成kettle同步脚本", notes = "根据模型ID生成kettle同步脚本")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @PostMapping("/{id}/generate")
    public Result<DiScriptVO> generateScript(@EgdCurUser EgdUser egdUser, @PathVariable Long id) {
        return Result.ok(this.modelScriptService.generateScript(egdUser, id));
    }

    @ApiOperation(value = "根据模型ID生成kettle校验脚本", notes = "根据模型ID生成kettle校验脚本")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @PostMapping("/{id}/generate/validate")
    public Result<DiScriptVO> generateValidateScript(@EgdCurUser EgdUser egdUser, @PathVariable Long id) {
        return Result.ok(this.modelScriptService.validateScript(egdUser, id));
    }

    @ApiOperation(value = "根据模型ID获取编辑模型地址")
    @ApiImplicitParams({@ApiImplicitParam(
            name = "id",
            required = true,
            value = "实体ID",
            paramType = "path")
    })
    @ResponseBody
    @PostMapping("/{id}/encryptionUrl")
    public Result<RepositoryUrlInfo> getEncryptionUrl(@EgdCurUser EgdUser egdUser, @PathVariable Long id,
                                                      @RequestParam(value = "scriptType", defaultValue = Script.MODEL_SCRIPT_TYPE_UPDATE) String scriptType) {
        return Result.ok(this.modelService.getEncryptionUrl(egdUser, id, scriptType));
    }
}
