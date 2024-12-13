package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.egrand.sweetapi.core.model.PageResult;
import com.egrand.sweetdata.core.enums.ModelTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.page.PageParams;
import com.egrand.sweetdata.core.provider.database.service.DatabaseQueryProviderService;
import com.egrand.sweetdata.core.utils.Constant;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.model.entity.*;
import com.egrand.sweetdata.web.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 模型数据服务接口实现
 */
@Service
@Slf4j
public class ModelDataServiceImpl implements ModelDataService {

    @Autowired
    private ModelService modelService;

    @Autowired
    private ModelTableService modelTableService;

    @Autowired
    private ModelSqlService modelSqlService;

    @Autowired
    private ModelMetaDataService modelMetaDataService;

    @Autowired
    private ScriptService scriptService;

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
            modelMetaDataList.forEach(modelMetaData -> colMapping.put(modelMetaData.getColumnName(), modelMetaData.getColumnChineseName()));
            pageResult.setExtra(colMapping);
            return pageResult;
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public int getModelSourceDataRows(EgdUser egdUser, Long id) {
        Model model = this.modelService.getById(id);
        if (null == model)
            throw new SweetMessageException("查找模型不存在，执行失败！");
        Script script = this.scriptService.getModelScript(egdUser, id, Script.MODEL_SCRIPT_TYPE_UPDATE);
        if (null == script)
            throw new SweetMessageException("未找到执行的脚本任务，执行错误！");
        Map<String, Object> runArgMap = new HashMap<>();
        // 组装运行参数
        Date curDate = new Date();
        runArgMap.put(Constant.SCRIPT_RUN_ARG_CUR_EXECUTE_TIME, DateUtil.formatDateTime(curDate));
        runArgMap.putAll(this.scriptService.getModelRunArg(egdUser, script));
        ModelTypeEnum modelTypeEnum = ModelTypeEnum.getEnum(model.getModelType());
        if (modelTypeEnum != null) {
            switch (modelTypeEnum) {
                case TABLE:
                    ModelTable modelTable = this.modelTableService.loadByModelId(egdUser, model.getId());
                    String modelTableDatabaseCode = modelTable.getDataSourceName();
                    // 获取执行SQL语句
                    String modelTableColumnEtlSql = model.getColumnEtlSql();
                    modelTableColumnEtlSql = this.replacePlaceholders(modelTableColumnEtlSql, runArgMap);
                    modelTableColumnEtlSql = StrUtil.replace(modelTableColumnEtlSql, "\'", "\\'");
                    try {
                        return this.databaseQueryProviderService.getCountBySql(modelTableDatabaseCode, modelTableColumnEtlSql);
                    } catch (Exception e) {
                        throw new SweetMessageException("获取数据异常！");
                    }
                case SQL:
                    // 获取数据源编码
                    ModelSql modelSql = this.modelSqlService.loadByModelId(egdUser, model.getId());
                    String modelSqlDatabaseCode = modelSql.getDataSourceName();
                    // 获取执行SQL语句
                    String modelSqlColumnEtlSql = model.getColumnEtlSql();
                    modelSqlColumnEtlSql = this.replacePlaceholders(modelSqlColumnEtlSql, runArgMap);
                    modelSqlColumnEtlSql = StrUtil.replace(modelSqlColumnEtlSql, "\'", "\\'");
                    try {
                        return this.databaseQueryProviderService.getCountBySql(modelSqlDatabaseCode, modelSqlColumnEtlSql);
                    } catch (Exception e) {
                        throw new SweetMessageException("获取数据异常！");
                    }
                // TODO 待完善
                case INTERFACE:
                case FILE:
                    break;
            }
        }
        return 0;
    }

    private String replacePlaceholders(String text, Map<String, Object> values) {
        Pattern pattern = Pattern.compile("\\$\\{([^}]+)\\}");
        Matcher matcher = pattern.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String key = matcher.group(1); // 获取括号中匹配的内容
            Object replacement = values.getOrDefault(key, "${" + key + "}"); // 获取替换的值，如果不存在则保持原样
            matcher.appendReplacement(sb, Matcher.quoteReplacement(String.valueOf(replacement)));
        }
        matcher.appendTail(sb);

        return sb.toString();
    }
}
