package com.egrand.sweetdata.web.service.factory.generate;

import cn.hutool.core.util.StrUtil;
import com.egrand.sweetdata.core.enums.ModelTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptGenerationDTO;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.*;
import com.egrand.sweetdata.web.service.DatabaseService;
import com.egrand.sweetdata.web.service.ModelSqlService;
import com.egrand.sweetdata.web.service.ModelTableService;
import com.egrand.sweetdata.web.service.factory.ModelDiScriptGenerateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@Slf4j
public class TableSQLDiScriptGenerateServiceImpl implements ModelDiScriptGenerateService {

    @Autowired
    private DatabaseService databaseService;

    @Autowired
    private ModelTableService modelTableService;

    @Autowired
    private ModelSqlService modelSqlService;

    @Override
    public DiScriptGenerationDTO generate(EgdUser egdUser, Model model, List<ModelMetaData> modelMetaDataList,
                                          ModelUpdatePolicy modelUpdatePolicy) throws SweetMessageException {

        //******************************************************************
        // 设置基础信息
        DiScriptGenerationDTO diScriptGenerationDTO = new DiScriptGenerationDTO();
        diScriptGenerationDTO.setRepId(String.valueOf(modelUpdatePolicy.getRepositoryId()));
        diScriptGenerationDTO.setDirId(modelUpdatePolicy.getDirId());
        diScriptGenerationDTO.setUpdateMethod(modelUpdatePolicy.getUpdateMethod());
        diScriptGenerationDTO.setSyncIncrementData(modelUpdatePolicy.syncStatus(ModelUpdatePolicy.UPDATE_RANGE_INCREMENT));
        diScriptGenerationDTO.setSyncModifyData(modelUpdatePolicy.syncStatus(ModelUpdatePolicy.UPDATE_RANGE_MODIFY));
        diScriptGenerationDTO.setSyncDeleteData(modelUpdatePolicy.syncStatus(ModelUpdatePolicy.UPDATE_RANGE_DELETE));
        diScriptGenerationDTO.setSplitPage(modelUpdatePolicy.calSplitPage());
        diScriptGenerationDTO.setPageLimit(modelUpdatePolicy.getPageLimit());
        diScriptGenerationDTO.setName("update" + "_" + model.getId());
        diScriptGenerationDTO.setModelType(model.getModelType());
        // 设置字段列
        List<String> fieldList = new ArrayList<>();
        List<String> fieldTypeList = new ArrayList<>();
        List<String> fieldFormatList = new ArrayList<>();
        modelMetaDataList.forEach(modelMetaData -> {
            fieldList.add(modelMetaData.getColumnName());
            fieldTypeList.add(modelMetaData.getColumnType());
            fieldFormatList.add(modelMetaData.getColumnFormat());
        });
        diScriptGenerationDTO.setFieldList(fieldList);
        diScriptGenerationDTO.setFieldTypeList(fieldTypeList);
        diScriptGenerationDTO.setFieldFormatList(fieldFormatList);
        // 设置匹配字段列
        diScriptGenerationDTO.setMatchFieldList(Arrays.asList(StrUtil.split(modelUpdatePolicy.getCompareField(), ",")));
        // 设置EtlSQL
        diScriptGenerationDTO.setSourceEtlSql(model.getColumnEtlSql());
        //******************************************************************

        Map<String, DatasourceDTO> datasourceDTOMap = new HashMap<>();
        //******************************************************************
        // 设置数据中台数据库连接
        Database platformDatabase = this.databaseService.loadPlatformDatabase();
        if (null == platformDatabase)
            throw new SweetMessageException("数据中台数据库未配置，请在数据连接中配置！");
        datasourceDTOMap.put("platform", platformDatabase.toDatasourceDTO());
        //******************************************************************

        //******************************************************************
        // 查找目标数据连接
        Database targetDatabase = this.databaseService.loadByDataSourceCode(model.getDatabaseCode());
        if (null == targetDatabase)
            throw new SweetMessageException("模型目标数据库配置错误！");
        diScriptGenerationDTO.setTargetTableSchema(model.getTableSchema());
        diScriptGenerationDTO.setTargetTableName(model.getTableName());
        datasourceDTOMap.put("target", targetDatabase.toDatasourceDTO());
        //******************************************************************

        //******************************************************************
        // 查找源数据连接
        String sourceDatabaseCode = "";
        ModelTypeEnum modelTypeEnum = ModelTypeEnum.getEnum(model.getModelType());
        switch (modelTypeEnum) {
            case TABLE:
                ModelTable modelTable = this.modelTableService.loadByModelId(egdUser, model.getId());
                sourceDatabaseCode = modelTable.getDataSourceName();
                break;
            case SQL:
                ModelSql modelSql = this.modelSqlService.loadByModelId(egdUser, model.getId());
                sourceDatabaseCode = modelSql.getDataSourceName();
                break;
        }
        Database sourceDatabase = this.databaseService.loadByDataSourceCode(sourceDatabaseCode);
        if (null == sourceDatabase)
            throw new SweetMessageException("模型源数据库配置错误！");
        datasourceDTOMap.put("source", sourceDatabase.toDatasourceDTO());
        // 设置源ETL分页SQL
        String etlPageSql = this.databaseService.getPageSqlByJdbcUrl(sourceDatabase.getUrl(), model.getColumnEtlSql());
        diScriptGenerationDTO.setSourceEtlPageSql(etlPageSql);
        // 设置源ETL计算总数SQL
        String etlTotalSql = this.databaseService.getCountSqlByJdbcUrl(sourceDatabase.getUrl(), model.getColumnEtlSql());
        diScriptGenerationDTO.setSourceEtlTotalSql(etlTotalSql);
        //******************************************************************

        // 设置所有数据连接
        diScriptGenerationDTO.setDatasourceDTOList(datasourceDTOMap);

        return diScriptGenerationDTO;
    }

    @Override
    public Boolean isMatch(String type) {
        return ModelTypeEnum.TABLE.getCode().equalsIgnoreCase(type)
                || ModelTypeEnum.SQL.getCode().equalsIgnoreCase(type);
    }
}
