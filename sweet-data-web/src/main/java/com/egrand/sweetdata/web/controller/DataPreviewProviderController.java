package com.egrand.sweetdata.web.controller;

import com.egrand.sweetdata.core.interceptor.ResultBody;
import com.egrand.sweetdata.core.provider.database.DataSourceWrap;
import com.egrand.sweetdata.core.provider.database.service.DataPreviewProviderService;
import com.egrand.sweetdata.core.provider.database.vo.PreviewDataVO;
import com.egrand.sweetdata.core.provider.database.vo.PreviewDownloadVO;
import com.egrand.sweetdata.database.service.DataSourceRepositoryService;
import com.egrand.sweetdata.web.annotation.EgdCurUser;
import com.egrand.sweetdata.web.model.EgdUser;
import com.egrand.sweetdata.web.model.entity.Database;
import com.egrand.sweetdata.web.service.DatabaseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import java.util.List;
import java.util.Map;

/**
 * 数据预览提供者Controller
 */
@Api(tags = "数据预览提供者Controller")
@RequestMapping("/sweetData/dataPreview")
@RestController
public class DataPreviewProviderController {

    @Autowired
    private DataPreviewProviderService dataPreviewProviderService;

    @Autowired
    private DataSourceRepositoryService dataSourceRepositoryService;

    @Autowired
    private DatabaseService databaseService;

    @ApiOperation(value = "数据预览", produces = "application/json")
    @PostMapping(value = "/previewData")
    public ResultBody<List<Map<String, Object>>> previewData(@EgdCurUser EgdUser egdUser,
                                                             @Validated @RequestBody PreviewDataVO previewDataVO) {
        Database database = this.databaseService.loadByDataSourceId(previewDataVO.getDatabaseName());
        DataSourceWrap dataSourceWrap = database.toDataSourceWrap();
        dataSourceWrap.setDataSource(dataSourceRepositoryService.getDataSource(database.getCode()));
        return ResultBody.<List<Map<String, Object>>>ok().data(this.dataPreviewProviderService.previewData(dataSourceWrap, previewDataVO));
    }

    @ApiOperation(value = "excel数据下载")
    @PostMapping(value = "/excelDownload")
    public void excelDownload(@EgdCurUser EgdUser egdUser, @Validated @RequestBody PreviewDownloadVO previewDownloadVO,
                              HttpServletResponse response) {
        Database database = this.databaseService.loadByDataSourceId(previewDownloadVO.getDatabaseName());
        DataSourceWrap dataSourceWrap = database.toDataSourceWrap();
        dataSourceWrap.setDataSource(dataSourceRepositoryService.getDataSource(database.getCode()));
        dataPreviewProviderService.excelDownload(dataSourceWrap, previewDownloadVO, response);
    }

    @ApiOperation(value = "excel数据下载根据原生sql")
    @PostMapping(value = "/excelDownloadByNativeSql")
    public void excelDownloadByNativeSql(@EgdCurUser EgdUser egdUser, @Validated @RequestBody PreviewDownloadVO previewDownloadVO,
                                         HttpServletResponse response) {
        Database database = this.databaseService.loadByDataSourceId(previewDownloadVO.getDatabaseName());
        DataSourceWrap dataSourceWrap = database.toDataSourceWrap();
        dataSourceWrap.setDataSource(dataSourceRepositoryService.getDataSource(database.getCode()));
        dataPreviewProviderService.excelDownloadByNativeSql(dataSourceWrap, previewDownloadVO, response);
    }
}
