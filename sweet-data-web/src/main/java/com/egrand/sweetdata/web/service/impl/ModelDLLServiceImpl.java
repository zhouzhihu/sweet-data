package com.egrand.sweetdata.web.service.impl;

import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.database.dto.BasicModelDTO;
import com.egrand.sweetdata.core.provider.database.dto.BasicModelMetaDataDTO;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.Database;
import com.egrand.sweetdata.web.model.entity.Model;
import com.egrand.sweetdata.web.model.entity.ModelMetaData;
import com.egrand.sweetdata.web.service.DatabaseService;
import com.egrand.sweetdata.web.service.ModelDLLService;
import com.egrand.sweetdata.web.service.ModelMetaDataService;
import com.egrand.sweetdata.web.service.ModelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 模型DLL服务接口实现
 */
@Service
@Slf4j
public class ModelDLLServiceImpl implements ModelDLLService {

    @Autowired
    private ModelService modelService;

    @Autowired
    private ModelMetaDataService modelMetaDataService;

    @Autowired
    private DatabaseService databaseService;

    @Autowired
    private DataBaseProviderService dataBaseProviderService;

    @Override
    public String getCreateTableDDL(EgdUser egdUser, String id) {
        Model model = this.modelService.getById(id);
        List<ModelMetaData> modelMetaDataList = this.modelMetaDataService.listByModelId(egdUser, id);
        if (null == model || null == modelMetaDataList || modelMetaDataList.size() == 0)
            throw new SweetMessageException("查找模型不存在，执行失败！");
        BasicModelDTO basicModelDTO = this.parseModelToBasicModel(model, modelMetaDataList);
        Database database = this.databaseService.loadByDataSourceCode(model.getDatabaseCode());
        if (database == null)
            throw new SweetMessageException("数据连接不存在");
        try {
            return this.dataBaseProviderService.getCreateTableDDL(database.toDatasourceDTO(), basicModelDTO);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public Boolean executeCreateDDL(EgdUser egdUser, String id) {
        Model model = this.modelService.getById(id);
        if (null == model)
            throw new SweetMessageException("查找模型不存在，执行失败！");
        Database database = this.databaseService.loadByDataSourceCode(model.getDatabaseCode());
        if (database == null)
            throw new SweetMessageException("数据连接不存在");
        String ddl = this.getCreateTableDDL(egdUser, id);
        try {
            return this.dataBaseProviderService.executeCreateDDL(database.toDatasourceDTO(), ddl);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public Boolean executeCreateDDL(EgdUser egdUser, String id, String ddl) {
        Model model = this.modelService.getById(id);
        if (null == model)
            throw new SweetMessageException("查找模型不存在，执行失败！");
        Database database = this.databaseService.loadByDataSourceCode(model.getDatabaseCode());
        if (database == null)
            throw new SweetMessageException("数据连接不存在");
        try {
            return this.dataBaseProviderService.executeCreateDDL(database.toDatasourceDTO(), ddl);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    /**
     * 模型转换为BasicModelDTO
     * @param model 模型实体
     * @param modelMetaDataList 模型结构
     * @return
     */
    private BasicModelDTO parseModelToBasicModel(Model model, List<ModelMetaData> modelMetaDataList) {
        BasicModelDTO basicModelDTO = new BasicModelDTO();
        basicModelDTO.setTableSchema(model.getTableSchema());
        basicModelDTO.setTableName(model.getTableName());
        List<BasicModelMetaDataDTO> basicModelMetaDataDTOList = new ArrayList<>();
        for (ModelMetaData modelMetaData : modelMetaDataList) {
            BasicModelMetaDataDTO basicModelMetaDataDTO = new BasicModelMetaDataDTO();
            basicModelMetaDataDTO.setColumnName(modelMetaData.getColumnName());
            basicModelMetaDataDTO.setColumnChineseName(modelMetaData.getColumnChineseName());
            basicModelMetaDataDTO.setColumnType(modelMetaData.getColumnType());
            basicModelMetaDataDTO.setColumnLength(modelMetaData.getColumnLength());
            basicModelMetaDataDTO.setColumnPrecision(modelMetaData.getColumnPrecision());
            basicModelMetaDataDTO.setColumnDescription(modelMetaData.getColumnDescription());
            basicModelMetaDataDTO.setIsPk(modelMetaData.getIsPk());
            basicModelMetaDataDTO.setUseAutoinc(modelMetaData.getUseAutoinc());
            basicModelMetaDataDTOList.add(basicModelMetaDataDTO);
        }
        basicModelDTO.setModelMetaDataList(basicModelMetaDataDTOList);
        return basicModelDTO;
    }
}
