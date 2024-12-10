package com.egrand.sweetdata.web.service.impl;

import com.egrand.sweetapi.core.model.PageResult;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.page.PageParams;
import com.egrand.sweetdata.core.provider.database.service.DatabaseQueryProviderService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.Model;
import com.egrand.sweetdata.web.model.entity.ModelMetaData;
import com.egrand.sweetdata.web.service.ModelDataService;
import com.egrand.sweetdata.web.service.ModelMetaDataService;
import com.egrand.sweetdata.web.service.ModelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 模型数据服务接口实现
 */
@Service
@Slf4j
public class ModelDataServiceImpl implements ModelDataService {

    @Autowired
    private ModelService modelService;

    @Autowired
    private ModelMetaDataService modelMetaDataService;

    @Autowired
    private DatabaseQueryProviderService databaseQueryProviderService;

    @Override
    public List<Map<String, Object>> listModelData(EgdUser egdUser, Long id) {
        Model model = this.modelService.getById(id);
        List<ModelMetaData> modelMetaDataList = this.modelMetaDataService.listByModelId(egdUser, id);
        if (null == model || null == modelMetaDataList || modelMetaDataList.size() == 0)
            throw new SweetMessageException("查找模型不存在，执行失败！");
        String sql = this.modelService.getModelSelectSQL(model, modelMetaDataList);
        try {
            return databaseQueryProviderService.preViewList(model.getDatabaseCode(), sql);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public PageResult getModelDataPage(EgdUser egdUser, Long id, PageParams pageParams) {
        Model model = this.modelService.getById(id);
        List<ModelMetaData> modelMetaDataList = this.modelMetaDataService.listByModelId(egdUser, id);
        if (null == model || null == modelMetaDataList || modelMetaDataList.size() == 0)
            throw new SweetMessageException("查找模型不存在，执行失败！");

        //******************************************************************
        // 计算需要显示的字段
        List<String> fieldList = pageParams.getFieldList();
        String sql;
        if (null == fieldList || fieldList.size() == 0)
            sql = this.modelService.getModelSelectSQL(model, modelMetaDataList);
        else {
            List<ModelMetaData> newModelMetaDataList = new ArrayList<>();
            for (String field : fieldList) {
                for (ModelMetaData modelMetaData : modelMetaDataList) {
                    if (modelMetaData.getColumnName().equals(field))
                        newModelMetaDataList.add(modelMetaData);
                }
            }
            if (newModelMetaDataList.size() == 0)
                throw new SweetMessageException("显示字段未指定，执行失败！");
            sql = this.modelService.getModelSelectSQL(model, newModelMetaDataList);
        }
        //******************************************************************

        try {
            PageResult pageResult = (PageResult) databaseQueryProviderService.preViewPageBySql(model.getDatabaseCode(), sql, pageParams);
            LinkedHashMap<String, Object> colMapping = new LinkedHashMap<>();
            modelMetaDataList.forEach(modelMetaData -> {
                colMapping.put(modelMetaData.getColumnName(), modelMetaData.getColumnChineseName());
            });
            pageResult.setExtra(colMapping);
            return pageResult;
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }
}
