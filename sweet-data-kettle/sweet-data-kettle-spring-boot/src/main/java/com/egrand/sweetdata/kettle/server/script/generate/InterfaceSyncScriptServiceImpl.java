package com.egrand.sweetdata.kettle.server.script.generate;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.egrand.sweetdata.core.enums.ModelTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.egrand.sweetdata.core.provider.script.ParameterDefinition;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptGenerationDTO;
import com.egrand.sweetdata.core.provider.script.vo.DiScriptVO;
import com.egrand.sweetdata.core.utils.DatabaseUtil;
import com.egrand.sweetdata.kettle.server.script.SyncScriptService;
import com.egrand.sweetdata.kettle.server.utils.JdbcUtils;
import org.pentaho.di.base.AbstractMeta;
import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.core.plugins.PluginRegistry;
import org.pentaho.di.core.plugins.StepPluginType;
import org.pentaho.di.repository.AbstractRepository;
import org.pentaho.di.repository.RepositoryDirectoryInterface;
import org.pentaho.di.trans.TransHopMeta;
import org.pentaho.di.trans.TransMeta;
import org.pentaho.di.trans.step.StepIOMetaInterface;
import org.pentaho.di.trans.step.StepMeta;
import org.pentaho.di.trans.steps.jsoninput.JsonInputField;
import org.pentaho.di.trans.steps.jsoninput.JsonInputMeta;
import org.pentaho.di.trans.steps.mergerows.MergeRowsMeta;
import org.pentaho.di.trans.steps.rest.RestMeta;
import org.pentaho.di.trans.steps.rowgenerator.RowGeneratorMeta;
import org.pentaho.di.trans.steps.scriptvalues_mod.ScriptValuesMetaMod;
import org.pentaho.di.trans.steps.scriptvalues_mod.ScriptValuesScript;
import org.pentaho.di.trans.steps.selectvalues.SelectMetadataChange;
import org.pentaho.di.trans.steps.selectvalues.SelectValuesMeta;
import org.pentaho.di.trans.steps.sort.SortRowsMeta;
import org.pentaho.di.trans.steps.synchronizeaftermerge.SynchronizeAfterMergeMeta;
import org.pentaho.di.trans.steps.tableinput.TableInputMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class InterfaceSyncScriptServiceImpl implements SyncScriptService {

    @Override
    public AbstractMeta generate(AbstractRepository abstractRepository, RepositoryDirectoryInterface directory, DatabaseMeta platformDatabaseMeta,
                                 DatabaseMeta sourceDatabaseMeta,
                                 DatabaseMeta targetDatabaseMeta, DiScriptGenerationDTO diScriptGenerationDTO) throws Exception {
        List<String> matchFieldList = diScriptGenerationDTO.getMatchFieldList();
        List<String> fieldList = diScriptGenerationDTO.getFieldList();
        List<String> fieldTypeList = diScriptGenerationDTO.getFieldTypeList();
        List<String> fieldFormatList = diScriptGenerationDTO.getFieldFormatList();

        //******************************************************************
        // 数据检查
        if (null == matchFieldList || matchFieldList.size() == 0)
            throw new SweetMessageException("匹配字段未设置，不能生成脚本！");
        Map<String, DatasourceDTO> datasourceDTOMap = diScriptGenerationDTO.getDatasourceDTOList();
        String targetSql = JdbcUtils.getTableQuerySql(datasourceDTOMap.get("target"), diScriptGenerationDTO.getTargetTableSchema(),
                diScriptGenerationDTO.getTargetTableName());
        if (StrUtil.isEmpty(targetSql))
            throw new SweetMessageException("目标同步Sql为空，不能生成脚本");
        //******************************************************************

        TransMeta transMeta = new TransMeta();
        // 设置转化的名称
        transMeta.setName(diScriptGenerationDTO.getName());
        // 设置运行参数
        for (ParameterDefinition parameterDefinition : diScriptGenerationDTO.getParameterDefinitionList()) {
            transMeta.addParameterDefinition(parameterDefinition.getKey(),
                    parameterDefinition.getDefaultValue(), parameterDefinition.getDescription());
        }
        // 添加转换的数据库连接
        transMeta.addDatabase(targetDatabaseMeta);
        // registry是给每个步骤生成一个标识Id用
        PluginRegistry registry = PluginRegistry.getInstance();

        //******************************************************************
        // 第一个生成记录
        RowGeneratorMeta rowGenerator = new RowGeneratorMeta();
        // 给表输入添加一个DatabaseMeta连接数据库
        rowGenerator.setRowLimit("1");
        rowGenerator.setNeverEnding(false);
        rowGenerator.setFieldName(new String[]{});
        String rowGeneratorPluginId = registry.getPluginId(StepPluginType.class, rowGenerator);
        // 添加RowGeneratorMeta到转换中
        StepMeta rowGeneratorMetaStep = new StepMeta(rowGeneratorPluginId, "生成记录", rowGenerator);
        // 给步骤添加在spoon工具中的显示位置
        rowGeneratorMetaStep.setDraw(true);
        rowGeneratorMetaStep.setLocation(112, 128);
        transMeta.addStep(rowGeneratorMetaStep);
        //******************************************************************

        //******************************************************************
        // 第二步请求参数生成
        ScriptValuesMetaMod scriptValuesMod = new ScriptValuesMetaMod();
        scriptValuesMod.setCompatible(false);
        scriptValuesMod.setOptimizationLevel("9");
        ScriptValuesScript scriptValuesScript = new ScriptValuesScript();
        scriptValuesScript.setScriptType(0);
        scriptValuesScript.setScriptName("Script 1");
        scriptValuesScript.setScript("var base_url = getVariable('BASE_URL', '');\n" +
                "var curTime = getVariable('CUR_EXECUTE_TIME', '0');\n" +
                "var lastTime = getVariable('LAST_EXECUTE_TIME', '0');\n" +
                "var url = '/sweetData/model/' + getVariable('LINK_ID', '') + '/runScriptResult';\n" +
                "url = base_url + url;\n" +
                "var body = '{\"curExecuteTime\":\"' + curTime + '\",\"lastExecuteTime\":\"' + lastTime + '\"}';");
        scriptValuesMod.setJSScripts(new ScriptValuesScript[]{scriptValuesScript});
        scriptValuesMod.setFieldname(new String[]{"url", "body"});
        scriptValuesMod.setRename(new String[]{"url", "body"});
        scriptValuesMod.setType(new int[] {2, 2});
        scriptValuesMod.setLength(new int[] {-1, -1});
        scriptValuesMod.setPrecision(new int[] {-1, -1});
        scriptValuesMod.setReplace(new boolean[] {false, false});
        String scriptValuesModPluginId = registry.getPluginId(StepPluginType.class, scriptValuesMod);
        // 添加ScriptValuesMetaMod到转换中
        StepMeta scriptValuesModMetaStep = new StepMeta(scriptValuesModPluginId, "请求参数生成", scriptValuesMod);
        // 给步骤添加在spoon工具中的显示位置
        scriptValuesModMetaStep.setDraw(true);
        scriptValuesModMetaStep.setLocation(224, 128);
        transMeta.addStep(scriptValuesModMetaStep);
        //******************************************************************

        //******************************************************************
        // 第三步请求同步数据
        RestMeta rest = new RestMeta();
        rest.setApplicationType("JSON");
        rest.setMethod("POST");
        rest.setUrlInField(true);
        rest.setDynamicMethod(false);
        rest.setUrlField("url");
        rest.setBodyField("body");
        rest.setHttpPassword("Encrypted ");
        rest.setTrustStorePassword("Encrypted ");
        rest.setPreemptive(false);
        rest.setFieldName("result");
        rest.setResultCodeFieldName("code");
        rest.setResponseTimeFieldName("timestamp");
        rest.setResponseHeaderFieldName("");
        String restPluginId = registry.getPluginId(StepPluginType.class, rest);
        // 添加RestMeta到转换中
        StepMeta restMetaStep = new StepMeta(restPluginId, "请求同步数据", rest);
        // 给步骤添加在spoon工具中的显示位置
        restMetaStep.setDraw(true);
        restMetaStep.setLocation(352, 128);
        transMeta.addStep(restMetaStep);
        //******************************************************************

        //******************************************************************
        // 第四步响应参数解释
        JsonInputMeta jsonInput = new JsonInputMeta();
        jsonInput.setRowLimit(0);
        jsonInput.setInFields(true);
        jsonInput.setIsAFile(false);
        jsonInput.setFieldValue("result");
        jsonInput.setDoNotFailIfNoFile(true);
        jsonInput.setIgnoreMissingPath(true);
        jsonInput.setDefaultPathLeafToNull(true);
        List<JsonInputField> jsonInputFieldList = new ArrayList<>();
        for (int i = 0; i < fieldList.size(); i++) {
            JsonInputField jsonInputField = new JsonInputField();
            jsonInputField.setName(fieldList.get(i));
            jsonInputField.setPath("$[*]." + fieldList.get(i));
            jsonInputField.setType(Arrays.asList(DatabaseUtil.fieldTypeCodes).indexOf(fieldTypeList.get(i)));
            jsonInputField.setLength(-1);
            jsonInputField.setPrecision(-1);
            jsonInputField.setFormat(fieldFormatList.get(i));
            jsonInputField.setTrimType("none");
            jsonInputField.setRepeated(false);
            jsonInputFieldList.add(jsonInputField);
        }
        jsonInput.setInputFields(jsonInputFieldList.toArray(new JsonInputField[0]));
        String jsonInputPluginId = registry.getPluginId(StepPluginType.class, jsonInput);
        // 添加JsonInputMeta到转换中
        StepMeta jsonInputMetaStep = new StepMeta(jsonInputPluginId, "响应参数解释", jsonInput);
        // 给步骤添加在spoon工具中的显示位置
        jsonInputMetaStep.setDraw(true);
        jsonInputMetaStep.setLocation(512, 128);
        transMeta.addStep(jsonInputMetaStep);
        //******************************************************************

        //******************************************************************
        // 第五步字段选择
        SelectValuesMeta selectValues = new SelectValuesMeta();
        selectValues.setSelectName(fieldList.toArray(new String[fieldList.size()]));
        String selectValuesPluginId = registry.getPluginId(StepPluginType.class, selectValues);
        // 添加SelectValuesMeta到转换中
        StepMeta selectValuesMetaStep = new StepMeta(selectValuesPluginId, "新记录字段选择", selectValues);
        // 给步骤添加在spoon工具中的显示位置
        selectValuesMetaStep.setDraw(true);
        selectValuesMetaStep.setLocation(640, 128);

        transMeta.addStep(selectValuesMetaStep);
        //******************************************************************

        //******************************************************************
        // 第六步新记录数据排序
        SortRowsMeta sortRows = new SortRowsMeta();
        sortRows.setDirectory("%%java.io.tmpdir%%");
        sortRows.setPrefix("out");
        sortRows.setSortSize("1000000");
        sortRows.setCompressFiles(false);
        sortRows.setOnlyPassingUniqueRows(false);
        sortRows.setFieldName(matchFieldList.toArray(new String[0]));
        boolean[] ascValues = new boolean[matchFieldList.size()];
        boolean[] caseValues = new boolean[matchFieldList.size()];
        boolean[] collatorValues = new boolean[matchFieldList.size()];
        int[] collatorStrengthValues = new int[matchFieldList.size()];
        boolean[] preSortedValues = new boolean[matchFieldList.size()];
        Arrays.fill(ascValues, true);
        Arrays.fill(caseValues, false);
        Arrays.fill(collatorValues, false);
        Arrays.fill(collatorStrengthValues, 0);
        Arrays.fill(preSortedValues, false);
        sortRows.setAscending(ascValues);
        sortRows.setCaseSensitive(caseValues);
        sortRows.setCollatorEnabled(collatorValues);
        sortRows.setCollatorStrength(collatorStrengthValues);
        sortRows.setPreSortedField(preSortedValues);
        String sortRowsPluginId = registry.getPluginId(StepPluginType.class, sortRows);
        // 添加SortRowsMeta到转换中
        StepMeta sortRowsMetaStep = new StepMeta(sortRowsPluginId, "新记录数据排序", sortRows);
        // 给步骤添加在spoon工具中的显示位置
        sortRowsMetaStep.setDraw(true);
        sortRowsMetaStep.setLocation(768, 128);
        transMeta.addStep(sortRowsMetaStep);
        //******************************************************************

        //*****************************************************************
        // 第七个目标表输入
        TableInputMeta targetTableInput = new TableInputMeta();
        String targetTableInputPluginId = registry.getPluginId(StepPluginType.class, targetTableInput);
        // 给表输入添加一个DatabaseMeta连接数据库
        targetTableInput.setDatabaseMeta(targetDatabaseMeta);
        targetTableInput.setSQL(targetSql);
        // 添加TableInputMeta到转换中
        StepMeta targetTableInputMetaStep = new StepMeta(targetTableInputPluginId, "目标表输入", targetTableInput);
        // 给步骤添加在spoon工具中的显示位置
        targetTableInputMetaStep.setDraw(true);
        targetTableInputMetaStep.setLocation(512, 256);
        transMeta.addStep(targetTableInputMetaStep);
        //******************************************************************

        //******************************************************************
        // 第八步目标字段格式化
        SelectValuesMeta targetSelectValues = new SelectValuesMeta();
        // 构建SelectMetadataChange数组
        List<SelectMetadataChange> selectMetadataChanges = new ArrayList<>();
        for (int i = 0; i < fieldList.size(); i++) {
            SelectMetadataChange change = new SelectMetadataChange(targetSelectValues);
            change.setName(fieldList.get(i));
            change.setRename(fieldList.get(i));
            change.setType(Arrays.asList(DatabaseUtil.fieldTypeCodes).indexOf(fieldTypeList.get(i)));
            change.setLength(-2);
            change.setPrecision(-2);
            change.setConversionMask(fieldFormatList.get(i));
            change.setDateFormatLenient(false);
            change.setLenientStringToNumber(false);
            selectMetadataChanges.add(change);
        }
        targetSelectValues.setMeta(selectMetadataChanges.toArray(new SelectMetadataChange[0]));
        String targetSelectValuesPluginId = registry.getPluginId(StepPluginType.class, targetSelectValues);
        // 添加SelectValuesMeta到转换中
        StepMeta targetSelectValuesMetaStep = new StepMeta(targetSelectValuesPluginId, "目标字段格式化", targetSelectValues);
        // 给步骤添加在spoon工具中的显示位置
        targetSelectValuesMetaStep.setDraw(true);
        targetSelectValuesMetaStep.setLocation(640, 256);
        transMeta.addStep(targetSelectValuesMetaStep);
        //******************************************************************

        //******************************************************************
        // 第九步目标记录数据排序
        SortRowsMeta targetSortRows = new SortRowsMeta();
        targetSortRows.setDirectory("%%java.io.tmpdir%%");
        targetSortRows.setPrefix("out");
        targetSortRows.setSortSize("1000000");
        targetSortRows.setCompressFiles(false);
        targetSortRows.setOnlyPassingUniqueRows(false);
        targetSortRows.setFieldName(matchFieldList.toArray(new String[0]));
        boolean[] targetAscValues = new boolean[matchFieldList.size()];
        boolean[] targetAscValuesCaseValues = new boolean[matchFieldList.size()];
        boolean[] targetCollatorValues = new boolean[matchFieldList.size()];
        int[] targetCollatorStrengthValues = new int[matchFieldList.size()];
        boolean[] targetPreSortedValues = new boolean[matchFieldList.size()];
        Arrays.fill(targetAscValues, true);
        Arrays.fill(targetAscValuesCaseValues, false);
        Arrays.fill(targetCollatorValues, false);
        Arrays.fill(targetCollatorStrengthValues, 0);
        Arrays.fill(targetPreSortedValues, false);
        targetSortRows.setAscending(targetAscValues);
        targetSortRows.setCaseSensitive(targetAscValuesCaseValues);
        targetSortRows.setCollatorEnabled(targetCollatorValues);
        targetSortRows.setCollatorStrength(targetCollatorStrengthValues);
        targetSortRows.setPreSortedField(targetPreSortedValues);
        String targetSortRowsPluginId = registry.getPluginId(StepPluginType.class, targetSortRows);
        // 添加SortRowsMeta到转换中
        StepMeta targetSortRowsMetaStep = new StepMeta(targetSortRowsPluginId, "目标数据排序", targetSortRows);
        // 给步骤添加在spoon工具中的显示位置
        targetSortRowsMetaStep.setDraw(true);
        targetSortRowsMetaStep.setLocation(768, 256);
        transMeta.addStep(targetSortRowsMetaStep);
        //******************************************************************

        //******************************************************************
        // 第十个步骤合并记录
        MergeRowsMeta mergeRows = new MergeRowsMeta();
        String mergeRowsPluginId = registry.getPluginId(StepPluginType.class, mergeRows);
        StepIOMetaInterface stepIOMeta = mergeRows.getStepIOMeta();
        stepIOMeta.getInfoStreams().get(0).setStepMeta(targetSortRowsMetaStep);
        stepIOMeta.getInfoStreams().get(1).setStepMeta(sortRowsMetaStep);
        mergeRows.setFlagField("flagfield");
        mergeRows.setKeyFields(matchFieldList.toArray(new String[matchFieldList.size()]));
        mergeRows.setValueFields(fieldList.toArray(new String[fieldList.size()]));
        // 添加MergeRowsMeta到转换中
        StepMeta mergeRowsMetaStep = new StepMeta(mergeRowsPluginId, "合并记录", mergeRows);
        transMeta.addStep(mergeRowsMetaStep);
        // 给步骤添加在spoon工具中的显示位置
        mergeRowsMetaStep.setDraw(true);
        mergeRowsMetaStep.setLocation(944, 208);
        transMeta.addStep(mergeRowsMetaStep);
        //******************************************************************

        //******************************************************************
        //第十一个步骤同步数据
        SynchronizeAfterMergeMeta synchronizeAfterMerge = new SynchronizeAfterMergeMeta();
        String synchronizeAfterPluginId = registry.getPluginId(StepPluginType.class, synchronizeAfterMerge);
        synchronizeAfterMerge.setCommitSize(10000); //设置事务提交数量
        // 给表输入添加一个DatabaseMeta连接数据库
        synchronizeAfterMerge.setDatabaseMeta(targetDatabaseMeta);
        synchronizeAfterMerge.setSchemaName(diScriptGenerationDTO.getTargetTableSchema());//数据表schema
        synchronizeAfterMerge.setTableName(diScriptGenerationDTO.getTargetTableName()); //数据表名称
        synchronizeAfterMerge.setUseBatchUpdate(true); //设置批量更新
        //设置用来查询的关键字
        String[] matchFields = matchFieldList.toArray(new String[matchFieldList.size()]);
        synchronizeAfterMerge.setKeyLookup(matchFields);
        synchronizeAfterMerge.setKeyStream(matchFields);
        String[] keyStream2 = new String[matchFieldList.size()];
        String[] keyCondition = new String[matchFieldList.size()];
        for (int i = 0; i < keyStream2.length; i++) {
            keyStream2[i] = "";
        }
        for (int i = 0; i < keyCondition.length; i++) {
            keyCondition[i] = "=";
        }
        synchronizeAfterMerge.setKeyStream2(keyStream2);// 一定要加上
        synchronizeAfterMerge.setKeyCondition(keyCondition);
        //设置要更新的字段
        List<Boolean> updateOrNotList = new ArrayList<>();
        String[] fields = fieldList.toArray(new String[fieldList.size()]);
        for (int i = 0; i < fields.length; i++) {
            boolean isHave = false;
            for (String field : matchFieldList) {
                if (fields[i].equalsIgnoreCase(field)) {
                    isHave = true;
                    break;
                }
            }
            if (isHave)
                updateOrNotList.add(false);
            else
                updateOrNotList.add(true);
        }
        synchronizeAfterMerge.setUpdateLookup(fields);
        synchronizeAfterMerge.setUpdateStream(fields);
        synchronizeAfterMerge.setUpdate(updateOrNotList.toArray(new Boolean[updateOrNotList.size()]));
        //设置高级属性(操作)
        synchronizeAfterMerge.setOperationOrderField("flagfield"); //设置操作标志字段名
        if (diScriptGenerationDTO.getSyncIncrementData())
            synchronizeAfterMerge.setOrderInsert("new");
        if (diScriptGenerationDTO.getSyncModifyData())
            synchronizeAfterMerge.setOrderUpdate("changed");
        if (diScriptGenerationDTO.getSyncDeleteData())
            synchronizeAfterMerge.setOrderDelete("deleted");
        // 添加SynchronizeAfterMergeMeta到转换中
        StepMeta synchronizeAfterMetaStep = new StepMeta(synchronizeAfterPluginId, "数据同步", synchronizeAfterMerge);
        transMeta.addStep(synchronizeAfterMetaStep);
        // 给步骤添加在spoon工具中的显示位置
        synchronizeAfterMetaStep.setDraw(true);
        synchronizeAfterMetaStep.setLocation(1120, 208);
        transMeta.addStep(synchronizeAfterMetaStep);
        //******************************************************************

        //******************************************************************
        //添加HOP把两个输入和合并的步骤关联
        transMeta.addTransHop(new TransHopMeta(rowGeneratorMetaStep, scriptValuesModMetaStep));
        transMeta.addTransHop(new TransHopMeta(scriptValuesModMetaStep, restMetaStep));
        transMeta.addTransHop(new TransHopMeta(restMetaStep, jsonInputMetaStep));
        transMeta.addTransHop(new TransHopMeta(jsonInputMetaStep, selectValuesMetaStep));
        transMeta.addTransHop(new TransHopMeta(selectValuesMetaStep, sortRowsMetaStep));

        transMeta.addTransHop(new TransHopMeta(targetTableInputMetaStep, targetSelectValuesMetaStep));
        transMeta.addTransHop(new TransHopMeta(targetSelectValuesMetaStep, targetSortRowsMetaStep));

        transMeta.addTransHop(new TransHopMeta(sortRowsMetaStep, mergeRowsMetaStep));
        transMeta.addTransHop(new TransHopMeta(targetSortRowsMetaStep, mergeRowsMetaStep));

        //添加HOP把合并和数据同步的步骤关联
        transMeta.addTransHop(new TransHopMeta(mergeRowsMetaStep, synchronizeAfterMetaStep));
        //******************************************************************
        return transMeta;
    }

    @Override
    public Boolean isMatch(String type, String updateMethod, Boolean syncIncrementData, Boolean syncModifyData, Boolean syncDeleteData, Boolean splitPage) {
        return ModelTypeEnum.INTERFACE.getCode().equalsIgnoreCase(type) && !splitPage;
    }

    @Override
    public JSONObject getScriptExtendedSetting() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.putOnce(DiScriptVO.SOURCE_OUTPUT_STEP_NAME, "新记录数据排序");
        jsonObject.putOnce(DiScriptVO.TARGET_OUTPUT_STEP_NAME, "目标数据排序");
        jsonObject.putOnce(DiScriptVO.INPUT_STEP_NAME, "数据同步");
        return jsonObject;
    }
}
