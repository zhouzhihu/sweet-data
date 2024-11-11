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
        diScriptGenerationDTO.setRepId(modelUpdatePolicy.getRepositoryId());
        diScriptGenerationDTO.setDirId(modelUpdatePolicy.getDirId());
        diScriptGenerationDTO.setUpdateMethod(modelUpdatePolicy.getUpdateMethod());
        diScriptGenerationDTO.setSyncIncrementData(modelUpdatePolicy.syncStatus(ModelUpdatePolicy.UPDATE_RANGE_INCREMENT));
        diScriptGenerationDTO.setSyncModifyData(modelUpdatePolicy.syncStatus(ModelUpdatePolicy.UPDATE_RANGE_MODIFY));
        diScriptGenerationDTO.setSyncDeleteData(modelUpdatePolicy.syncStatus(ModelUpdatePolicy.UPDATE_RANGE_DELETE));
        diScriptGenerationDTO.setSplitPage(modelUpdatePolicy.calSplitPage());
        diScriptGenerationDTO.setPageLimit(modelUpdatePolicy.getPageLimit());
        diScriptGenerationDTO.setName(model.getModelName() + "[数据同步脚本]");
        diScriptGenerationDTO.setModelType(model.getModelType());
        // 设置字段列
        List<String> fieldList = new ArrayList<>();
        modelMetaDataList.forEach(modelMetaData -> fieldList.add(modelMetaData.getColumnName()));
        diScriptGenerationDTO.setFieldList(fieldList);
        // 设置匹配字段列
        diScriptGenerationDTO.setMatchFieldList(Arrays.asList(StrUtil.split(modelUpdatePolicy.getCompareField(), ",")));
        // 设置EtlSQL
        // TODO 要根据SQL变量填充SQL语句，例如：最后更新时间等
        diScriptGenerationDTO.setSourceEtlSql(model.getColumnEtlSql());
        //******************************************************************

        //******************************************************************
        // 查找目标数据连接
        Map<String, DatasourceDTO> datasourceDTOMap = new HashMap<>();
        Database targetDatabase = this.databaseService.loadByDataSourceCode(model.getDatabaseCode());
        if (null == targetDatabase)
            throw new SweetMessageException("模型目标数据库配置错误！");
        diScriptGenerationDTO.setTargetDatabaseCode(targetDatabase.getName());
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
        diScriptGenerationDTO.setSourceDatabaseCode(sourceDatabase.getName());
        datasourceDTOMap.put("source", sourceDatabase.toDatasourceDTO());
        // 设置所有数据连接
        diScriptGenerationDTO.setDatasourceDTOList(datasourceDTOMap);
        //******************************************************************

        return diScriptGenerationDTO;
    }

    @Override
    public Boolean isMatch(String type) {
        return ModelTypeEnum.TABLE.getCode().equalsIgnoreCase(type)
                || ModelTypeEnum.SQL.getCode().equalsIgnoreCase(type);
    }
}
