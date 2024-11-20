package com.egrand.sweetdata.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.provider.database.dto.BasicModelDTO;
import com.egrand.sweetdata.core.provider.database.dto.BasicModelMetaDataDTO;
import com.egrand.sweetdata.core.web.EgdCurUser;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.core.page.PageParams;
import com.egrand.sweetdata.web.model.dto.DatabaseSaveDTO;
import com.egrand.sweetdata.web.model.dto.DatabaseUpdateDTO;
import com.egrand.sweetdata.web.model.entity.Database;
import com.egrand.sweetdata.web.model.vo.TableAndViewVO;
import com.egrand.sweetdata.web.service.DatabaseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@Api(tags = "数据连接API")
@RequestMapping("/sweetData/database")
@RestController
public class DataBaseController {

    @Autowired
    private DatabaseService databaseService;

    @ApiOperation(value = "保存实体", notes = "保存实体")
    @ResponseBody
    @PostMapping
    public Result<Database> save(@EgdCurUser EgdUser egdUser, @RequestBody @Validated DatabaseSaveDTO databaseSaveDTO) {
        return Result.ok(this.databaseService.save(egdUser, databaseSaveDTO));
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
    public Result<Database> get(@EgdCurUser EgdUser egdUser, @PathVariable String id) {
        Database entity = this.databaseService.getById(id);
        if(null == entity)
            return Result.error("您查询的实体不存在！");
        return Result.ok(entity);
    }

    @ApiOperation(value = "根据ID更新数据", notes = "根据ID更新数据")
    @ResponseBody
    @PutMapping("/{id}")
    public Result<Boolean> update(@EgdCurUser EgdUser egdUser, @PathVariable String id, @RequestBody @Validated DatabaseUpdateDTO databaseUpdateDTO){
        return Result.ok(this.databaseService.update(egdUser, id, databaseUpdateDTO));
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
        return Result.ok(this.databaseService.delete(egdUser, ids));
    }

    @ApiOperation(value = "获取所有列表数据", notes = "获取所有列表数据")
    @GetMapping(value = "/list")
    public Result<List<Database>> list(@EgdCurUser EgdUser egdUser) {
        return Result.ok(this.databaseService.list(egdUser));
    }

    @ApiOperation(value = "获取分页数据", notes = "获取分页数据")
    @PostMapping(value = "/page")
    public Result<IPage> page(@EgdCurUser EgdUser egdUser, @RequestBody @Validated PageParams pageParams) {
        return Result.ok(this.databaseService.page(egdUser, pageParams.toPage()));
    }

    @ApiOperation(value = "数据连接测试连接是否成功", notes = "数据连接测试连接是否成功")
    @ResponseBody
    @GetMapping("/{id}/test")
    public Result<Boolean> testConnection(@EgdCurUser EgdUser egdUser, @PathVariable String id) {
        return Result.ok(this.databaseService.testConnection(egdUser, id));
    }

    @ApiOperation(value = "查询所有schema模式", notes = "查询所有schema模式")
    @ResponseBody
    @GetMapping("/{id}/schema")
    public Result<List<String>> allSchema(@EgdCurUser EgdUser egdUser, @PathVariable String id) {
        return Result.ok(this.databaseService.getSchemas(egdUser, id));
    }

    @ApiOperation(value = "查询所有table表", notes = "查询所有table表")
    @ResponseBody
    @GetMapping("/{id}/table")
    public Result<List<String>> allTable(@EgdCurUser EgdUser egdUser, @PathVariable String id,
                                         @RequestParam(required = false, value = "schema") String schema) {
        return Result.ok(this.databaseService.getTables(egdUser, id, schema));
    }

    @ApiOperation(value = "查询所有view视图", notes = "查询所有view视图")
    @ResponseBody
    @GetMapping("/{id}/view")
    public Result<List<String>> allView(@EgdCurUser EgdUser egdUser, @PathVariable String id,
                                         @RequestParam(required = false, value = "schema") String schema) {
        return Result.ok(this.databaseService.getViews(egdUser, id, schema));
    }

    @ApiOperation(value = "查询所有synonyms同义词", notes = "查询所有synonyms同义词")
    @ResponseBody
    @GetMapping("/{id}/synonyms")
    public Result<List<String>> allSynonyms(@EgdCurUser EgdUser egdUser, @PathVariable String id,
                                        @RequestParam(required = false, value = "schema") String schema) {
        return Result.ok(this.databaseService.getSynonyms(egdUser, id, schema));
    }

    @ApiOperation(value = "查询所有procedure存储过程", notes = "查询所有procedure存储过程")
    @ResponseBody
    @GetMapping("/{id}/procedure")
    public Result<List<String>> allProcedure(@EgdCurUser EgdUser egdUser, @PathVariable String id) {
        return Result.ok(this.databaseService.getProcedures(egdUser, id));
    }

    @ApiOperation(value = "查询所有table表和view视图", notes = "查询所有table表和view视图")
    @ResponseBody
    @GetMapping("/{id}/tableAndView")
    public Result<TableAndViewVO> allTableAndView(@EgdCurUser EgdUser egdUser, @PathVariable String id,
                                                  @RequestParam(required = false, value = "schema") String schema) {
        return Result.ok(this.databaseService.getTableAndView(egdUser, id, schema));
    }

    @ApiOperation(value = "查询表基础模型信息", notes = "查询表基础模型信息")
    @ResponseBody
    @GetMapping("/{id}/table/{tableName}/basicModel")
    public Result<BasicModelDTO> tableBasicModel(@EgdCurUser EgdUser egdUser, @PathVariable String id,
                                                 @RequestParam(required = false, value = "schema") String schema,
                                                 @PathVariable String tableName) {
        return Result.ok(this.databaseService.getTableBasicModel(egdUser, id, schema, tableName));
    }

    @ApiOperation(value = "查询多个表基础模型信息", notes = "查询多个表基础模型信息")
    @ResponseBody
    @GetMapping("/{id}/table/basicModel")
    public Result<List<BasicModelDTO>> tablesBasicModel(@EgdCurUser EgdUser egdUser, @PathVariable String id,
                                                  @RequestParam(required = false, value = "schema") String schema,
                                                  @RequestParam("tableNames") List<String> tableNameList) {
        return Result.ok(this.databaseService.getTableBasicModel(egdUser, id, schema, tableNameList));
    }

    @ApiOperation(value = "从SQL中获取模型结构", notes = "从SQL中获取模型结构")
    @ResponseBody
    @PostMapping("/{id}/sql/basicModelMetaData")
    public Result<List<BasicModelMetaDataDTO>> tableBasicModel(@EgdCurUser EgdUser egdUser, @PathVariable String id, @RequestBody String sql) {
        return Result.ok(this.databaseService.getSqlModelMetaData(egdUser, id, sql));
    }

    @ApiOperation(value = "获取表的查询sql", notes = "获取表的查询sql")
    @ResponseBody
    @GetMapping("/{id}/table/{tableName}/select")
    public Result<String> tableSelect(@EgdCurUser EgdUser egdUser, @PathVariable String id,
                                                 @RequestParam(required = false, value = "schema") String schema,
                                                 @PathVariable String tableName) {
        return Result.ok(this.databaseService.getTableQuerySql(egdUser, id, schema, tableName));
    }

    @ApiOperation(value = "根据SQL查询数据", notes = "根据SQL查询数据")
    @ResponseBody
    @PostMapping("/{id}/query")
    public Result<List<Map<String, Object>>> query(@EgdCurUser EgdUser egdUser, @PathVariable String id, @RequestBody String sql) {
        return Result.ok(this.databaseService.query(egdUser, id, sql));
    }

    @ApiOperation(value = "删除table表", notes = "删除table表")
    @ResponseBody
    @PostMapping("/{id}/table/{tableName}/dropTable")
    public Result<Boolean> dropTable(@EgdCurUser EgdUser egdUser, @PathVariable String id,
                                                 @RequestParam(required = false, value = "schema") String schema,
                                                 @PathVariable String tableName) {
        return Result.ok(this.databaseService.dropTable(egdUser, id, schema, tableName));
    }
}
