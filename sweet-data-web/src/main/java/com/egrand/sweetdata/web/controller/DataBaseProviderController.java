package com.egrand.sweetdata.web.controller;

import com.egrand.sweetdata.core.interceptor.ResultBody;
import com.egrand.sweetdata.core.provider.database.DataSourceWrap;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
import com.egrand.sweetdata.core.provider.database.vo.CreateTableVO;
import com.egrand.sweetdata.core.provider.database.vo.ExecuteDDLVO;
import com.egrand.sweetdata.database.service.DataSourceRepositoryService;
import com.egrand.sweetdata.web.annotation.EgdCurUser;
import com.egrand.sweetdata.web.model.EgdUser;
import com.egrand.sweetdata.web.model.entity.Database;
import com.egrand.sweetdata.web.service.DatabaseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;

/**
 * 数据库提供者Controller
 */
@Api(tags = "数据库提供者Controller")
@RequestMapping("/sweetData/databaseManage")
@RestController
public class DataBaseProviderController {

    @Autowired
    private DataBaseProviderService dataBaseProviderService;

    @Autowired
    private DataSourceRepositoryService dataSourceRepositoryService;

    @Autowired
    private DatabaseService databaseService;

    @ApiOperation(value = "生成建表语句", notes = "根据传入字段生成建表语句", produces = "application/json")
    @PostMapping(value = "/getCreateTableDDL")
    public ResultBody<String> getCreateTableDDL(@EgdCurUser EgdUser egdUser, @RequestBody CreateTableVO createTableVO) {
        Database database = this.databaseService.loadByDataSourceId(createTableVO.getDatabaseName());
        DataSourceWrap dataSourceWrap = database.toDataSourceWrap();
        dataSourceWrap.setDataSource(dataSourceRepositoryService.getDataSource(database.getCode()));
        return this.dataBaseProviderService.getCreateTableDDL(dataSourceWrap, createTableVO);
    }

    @ApiOperation(value = "建表", notes = "根据传入字段建表", produces = "application/json")
    @PostMapping(value = "/executeCreateDDL")
    public ResultBody<Boolean> executeCreateDDL(@EgdCurUser EgdUser egdUser, @RequestBody ExecuteDDLVO executeDDLVO){
        Database database = this.databaseService.loadByDataSourceId(executeDDLVO.getDatabaseName());
        DataSourceWrap dataSourceWrap = database.toDataSourceWrap();
        dataSourceWrap.setDataSource(dataSourceRepositoryService.getDataSource(database.getCode()));
        return dataBaseProviderService.executeCreateDDL(dataSourceWrap, executeDDLVO);
    }
}
