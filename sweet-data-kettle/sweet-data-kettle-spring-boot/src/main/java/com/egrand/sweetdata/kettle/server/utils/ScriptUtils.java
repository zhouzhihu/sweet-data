package com.egrand.sweetdata.kettle.server.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
import com.egrand.sweetdata.core.provider.script.FieldValidation;
import com.egrand.sweetdata.core.provider.script.ParameterDefinition;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptIndicatorRuleDTO;
import com.egrand.sweetdata.core.utils.DatabaseUtil;
import com.egrand.sweetdata.core.utils.SpringContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.pentaho.di.core.ObjectLocationSpecificationMethod;
import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.core.plugins.PluginRegistry;
import org.pentaho.di.core.plugins.StepPluginType;
import org.pentaho.di.job.JobHopMeta;
import org.pentaho.di.job.JobMeta;
import org.pentaho.di.job.entries.job.JobEntryJob;
import org.pentaho.di.job.entries.special.JobEntrySpecial;
import org.pentaho.di.job.entries.success.JobEntrySuccess;
import org.pentaho.di.job.entries.trans.JobEntryTrans;
import org.pentaho.di.job.entry.JobEntryCopy;
import org.pentaho.di.repository.AbstractRepository;
import org.pentaho.di.trans.TransHopMeta;
import org.pentaho.di.trans.TransMeta;
import org.pentaho.di.trans.step.StepErrorMeta;
import org.pentaho.di.trans.step.StepMeta;
import org.pentaho.di.trans.steps.dummytrans.DummyTransMeta;
import org.pentaho.di.trans.steps.fieldsplitter.FieldSplitterMeta;
import org.pentaho.di.trans.steps.getvariable.GetVariableMeta;
import org.pentaho.di.trans.steps.groupby.GroupByMeta;
import org.pentaho.di.trans.steps.insertupdate.InsertUpdateMeta;
import org.pentaho.di.trans.steps.jsoninput.JsonInputField;
import org.pentaho.di.trans.steps.jsoninput.JsonInputMeta;
import org.pentaho.di.trans.steps.rest.RestMeta;
import org.pentaho.di.trans.steps.rowgenerator.RowGeneratorMeta;
import org.pentaho.di.trans.steps.rowsfromresult.RowsFromResultMeta;
import org.pentaho.di.trans.steps.rowstoresult.RowsToResultMeta;
import org.pentaho.di.trans.steps.scriptvalues_mod.ScriptValuesMetaMod;
import org.pentaho.di.trans.steps.scriptvalues_mod.ScriptValuesMod;
import org.pentaho.di.trans.steps.scriptvalues_mod.ScriptValuesScript;
import org.pentaho.di.trans.steps.setvariable.SetVariableMeta;
import org.pentaho.di.trans.steps.sort.SortRowsMeta;
import org.pentaho.di.trans.steps.systemdata.SystemDataMeta;
import org.pentaho.di.trans.steps.systemdata.SystemDataTypes;
import org.pentaho.di.trans.steps.tableinput.TableInputMeta;
import org.pentaho.di.trans.steps.tableoutput.TableOutputMeta;
import org.pentaho.di.trans.steps.validator.Validation;
import org.pentaho.di.trans.steps.validator.ValidatorMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

/**
 * kettle脚本工具类
 */
@Slf4j
public class ScriptUtils {
    /**
     * 创建分页执行工作主流程
     * @param abstractRepository 资源库对象
     * @param name 工作名称
     * @param directoryPath 目录路径
     * @param queryPageTransName 查询总页数转换名称
     * @param loopExecuteJobName 循环执行工作名称
     * @param parameterDefinitionList 参数定义列表
     * @return JobMeta
     */
    public static JobMeta createPageExecuteMainJob(AbstractRepository abstractRepository, String name,
                                                   String directoryPath, String queryTotalTransName, String queryPageTransName,
                                                   String loopExecuteJobName, List<ParameterDefinition> parameterDefinitionList) throws Exception {
        //******************************************************************
        // 构建JobMeta基本信息
        JobMeta jobMeta = new JobMeta();
        // 设置转化的名称
        jobMeta.setName(name);
        // 设置工作状态
        jobMeta.setJobstatus(0);
        // 设置运行参数
        for (ParameterDefinition parameterDefinition : parameterDefinitionList) {
            jobMeta.addParameterDefinition(parameterDefinition.getKey(),
                    parameterDefinition.getDefaultValue(), parameterDefinition.getDescription());
        }
        //******************************************************************

        //******************************************************************
        // 第一步创建作业开始节点
        JobEntryCopy start = new JobEntryCopy(createJobEntryStart());
        start.setDrawn();
        start.setLocation(208, 160);
        jobMeta.addJobEntry(start);
        //******************************************************************

        //******************************************************************
        // 第二步创建获取总数节点
        JobEntryCopy queryTotal = new JobEntryCopy(createJobEntryTrans(abstractRepository, directoryPath, queryTotalTransName));
        // 设置job中的转换名称
        queryTotal.setName(queryTotalTransName);
        queryTotal.setDrawn(true);
        // 这个一定要加，不然会报错空指针异常
        queryTotal.setLocation(304, 160);
        jobMeta.addJobEntry(queryTotal);
        //******************************************************************

        //******************************************************************
        // 第三步创建获取分页节点
        JobEntryCopy queryPage = new JobEntryCopy(createJobEntryTrans(abstractRepository, directoryPath, queryPageTransName));
        // 设置job中的转换名称
        queryPage.setName(queryPageTransName);
        queryPage.setDrawn(true);
        // 这个一定要加，不然会报错空指针异常
        queryPage.setLocation(416, 160);
        jobMeta.addJobEntry(queryPage);
        //******************************************************************

        //******************************************************************
        // 第三步创建循环分页执行节点
        JobEntryCopy loopExecute = new JobEntryCopy(createJobEntryJob(abstractRepository, directoryPath, loopExecuteJobName));
        // 设置job中的转换名称
        loopExecute.setName(loopExecuteJobName);
        loopExecute.setDrawn(true);
        // 这个一定要加，不然会报错空指针异常
        loopExecute.setLocation(560, 160);
        jobMeta.addJobEntry(loopExecute);
        //******************************************************************

        //******************************************************************
        // 第四步创建成功节点
        JobEntryCopy success = new JobEntryCopy(createJobEntrySuccess());
        success.setDrawn();
        success.setLocation(816, 160);
        jobMeta.addJobEntry(success);
        //******************************************************************

        //******************************************************************
        // 创建节点连接
        jobMeta.addJobHop(new JobHopMeta(start, queryTotal));
        jobMeta.addJobHop(new JobHopMeta(queryTotal, queryPage));
        jobMeta.addJobHop(new JobHopMeta(queryPage, loopExecute));
        jobMeta.addJobHop(new JobHopMeta(loopExecute, success));
        //******************************************************************
        return jobMeta;
    }

    /**
     * 创建计算总数转换流程
     * @param name 名称
     * @param etlTotalSql 计算总数同步SQL
     * @param sourceDatabaseMeta 源数据库
     * @return 计算分页转换流程
     */
    public static TransMeta creatQueryTotalTrans(String name, String etlTotalSql, DatabaseMeta sourceDatabaseMeta) {
        //******************************************************************
        // 构建TransMeta基本信息
        TransMeta transMeta = new TransMeta();
        // 设置转化的名称
        transMeta.setName(name);
        // 添加转换的数据库连接
        transMeta.addDatabase(sourceDatabaseMeta);
        // registry是给每个步骤生成一个标识Id用
        PluginRegistry registry = PluginRegistry.getInstance();
        //******************************************************************

        //******************************************************************
        // 第一步查询同步数据总数
        TableInputMeta totalTableInput = new TableInputMeta();
        // 给表输入添加一个DatabaseMeta连接数据库
        totalTableInput.setDatabaseMeta(sourceDatabaseMeta);
        totalTableInput.setSQL(etlTotalSql);
        // 替换SQL里面的变量
        totalTableInput.setVariableReplacementActive(true);
        String totalTableInputPluginId = registry.getPluginId(StepPluginType.class, totalTableInput);
        // 添加TableInputMeta到转换中
        StepMeta totalTableInputMetaStep = new StepMeta(totalTableInputPluginId, "查询同步数据总数", totalTableInput);
        // 给步骤添加在spoon工具中的显示位置
        totalTableInputMetaStep.setDraw(true);
        totalTableInputMetaStep.setLocation(336, 336);
        transMeta.addStep(totalTableInputMetaStep);
        //******************************************************************

        //******************************************************************
        // 第二步设置数据总数变量
        SetVariableMeta setVariable = new SetVariableMeta();
        setVariable.setFieldName(new String[] { "total" });
        setVariable.setVariableName(new String[] { "TOTAL" });
        setVariable.setVariableType(new int[] { 3 });
        setVariable.setDefaultValue(new String[] { "0" });
        String setVariablePluginId = registry.getPluginId(StepPluginType.class, setVariable);
        // 添加SetVariableMeta到转换中
        StepMeta setVariableMetaStep = new StepMeta(setVariablePluginId, "设置数据总数变量", setVariable);
        // 给步骤添加在spoon工具中的显示位置
        setVariableMetaStep.setDraw(true);
        setVariableMetaStep.setLocation(608, 336);
        transMeta.addStep(setVariableMetaStep);
        //******************************************************************
        //******************************************************************
        //添加HOP
        transMeta.addTransHop(new TransHopMeta(totalTableInputMetaStep, setVariableMetaStep));
        //******************************************************************
        return transMeta;
    }

    /**
     * 创建计算总数转换流程
     * @param name 名称
     * @return 计算分页转换流程
     */
    public static TransMeta creatQueryTotalTrans(String name) {
        //******************************************************************
        // 构建TransMeta基本信息
        TransMeta transMeta = new TransMeta();
        // 设置转化的名称
        transMeta.setName(name);
        // registry是给每个步骤生成一个标识Id用
        PluginRegistry registry = PluginRegistry.getInstance();
        //******************************************************************

        //******************************************************************
        // 第一步生成记录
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
        rowGeneratorMetaStep.setLocation(144, 288);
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
                "var body = '{\"is_count\": 1, \"curExecuteTime\":\"' + curTime + '\", \"lastExecuteTime\":\"' + lastTime + '\"}';");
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
        scriptValuesModMetaStep.setLocation(288, 288);
        transMeta.addStep(scriptValuesModMetaStep);
        //******************************************************************

        //******************************************************************
        // 第三步请求总数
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
        StepMeta restMetaStep = new StepMeta(restPluginId, "请求总数", rest);
        // 给步骤添加在spoon工具中的显示位置
        restMetaStep.setDraw(true);
        restMetaStep.setLocation(448, 288);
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
        JsonInputField jsonInputField = new JsonInputField();
        jsonInputField.setName("total");
        jsonInputField.setPath("$.result");
        jsonInputField.setType(5);
        jsonInputField.setLength(-1);
        jsonInputField.setPrecision(-1);
        jsonInputField.setTrimType("none");
        jsonInputField.setRepeated(false);
        jsonInputFieldList.add(jsonInputField);
        jsonInput.setInputFields(jsonInputFieldList.toArray(new JsonInputField[0]));
        String jsonInputPluginId = registry.getPluginId(StepPluginType.class, jsonInput);
        // 添加JsonInputMeta到转换中
        StepMeta jsonInputMetaStep = new StepMeta(jsonInputPluginId, "响应参数解释", jsonInput);
        // 给步骤添加在spoon工具中的显示位置
        jsonInputMetaStep.setDraw(true);
        jsonInputMetaStep.setLocation(592, 288);
        transMeta.addStep(jsonInputMetaStep);
        //******************************************************************

        //******************************************************************
        // 第五步设置数据总数变量
        SetVariableMeta setVariable = new SetVariableMeta();
        setVariable.setFieldName(new String[] { "total" });
        setVariable.setVariableName(new String[] { "TOTAL" });
        setVariable.setVariableType(new int[] { 3 });
        setVariable.setDefaultValue(new String[] { "0" });
        String setVariablePluginId = registry.getPluginId(StepPluginType.class, setVariable);
        // 添加SetVariableMeta到转换中
        StepMeta setVariableMetaStep = new StepMeta(setVariablePluginId, "设置数据总数变量", setVariable);
        // 给步骤添加在spoon工具中的显示位置
        setVariableMetaStep.setDraw(true);
        setVariableMetaStep.setLocation(736, 288);
        transMeta.addStep(setVariableMetaStep);
        //******************************************************************
        //******************************************************************
        //添加HOP
        transMeta.addTransHop(new TransHopMeta(rowGeneratorMetaStep, scriptValuesModMetaStep));
        transMeta.addTransHop(new TransHopMeta(scriptValuesModMetaStep, restMetaStep));
        transMeta.addTransHop(new TransHopMeta(restMetaStep, jsonInputMetaStep));
        transMeta.addTransHop(new TransHopMeta(jsonInputMetaStep, setVariableMetaStep));
        //******************************************************************
        return transMeta;
    }

    /**
     * 创建计算分页转换流程
     * @param name 名称
     * @param diScriptIndicatorRuleDTOList 指标规则列表
     * @return 计算分页转换流程
     */
    public static TransMeta creatIndicatorQueryTotalTrans(String name, List<DiScriptIndicatorRuleDTO> diScriptIndicatorRuleDTOList) throws Exception {
        DataBaseProviderService dataBaseProviderService = SpringContextHolder.getBean(DataBaseProviderService.class);
        //******************************************************************
        // 构建TransMeta基本信息
        TransMeta transMeta = new TransMeta();
        // 设置转化的名称
        transMeta.setName(name);
        // registry是给每个步骤生成一个标识Id用
        PluginRegistry registry = PluginRegistry.getInstance();
        //******************************************************************

        //******************************************************************
        // 第一步查询同步数据总数
        int i = 1;
        List<StepMeta> totalTableInputMetaStepList = new ArrayList<>();
        for (DiScriptIndicatorRuleDTO ruleDTO : diScriptIndicatorRuleDTOList) {
            DatabaseMeta databaseMeta = new DatabaseMeta(dataBaseProviderService.getDataBaseXml(ruleDTO.getRuleDatasource()));
            transMeta.addDatabase(databaseMeta);
            TableInputMeta totalTableInput = new TableInputMeta();
            // 给表输入添加一个DatabaseMeta连接数据库
            totalTableInput.setDatabaseMeta(databaseMeta);
            totalTableInput.setSQL(ruleDTO.getTotalSql());
            // 替换SQL里面的变量
            totalTableInput.setVariableReplacementActive(true);
            String totalTableInputPluginId = registry.getPluginId(StepPluginType.class, totalTableInput);
            // 添加TableInputMeta到转换中
            StepMeta totalTableInputMetaStep = new StepMeta(totalTableInputPluginId, "查询同步数据总数" + i, totalTableInput);
            // 给步骤添加在spoon工具中的显示位置
            totalTableInputMetaStep.setDraw(true);
            totalTableInputMetaStep.setLocation(336, 336 + (i-1)*4);
            transMeta.addStep(totalTableInputMetaStep);
            totalTableInputMetaStepList.add(totalTableInputMetaStep);
            i++;
        }
        //******************************************************************

        //******************************************************************
        // 第二步排序记录
        SortRowsMeta sortRows = new SortRowsMeta();
        sortRows.setDirectory("%%java.io.tmpdir%%");
        sortRows.setPrefix("out");
        sortRows.setSortSize("1000000");
        sortRows.setCompressFiles(false);
        sortRows.setOnlyPassingUniqueRows(false);
        sortRows.setFieldName(new String[] { "total" });
        sortRows.setAscending(new boolean[] { false });
        sortRows.setCaseSensitive(new boolean[] { false });
        sortRows.setCollatorEnabled(new boolean[] { false });
        sortRows.setCollatorStrength(new int[] { 0 });
        sortRows.setPreSortedField(new boolean[] { false });
        String sortRowsPluginId = registry.getPluginId(StepPluginType.class, sortRows);
        // 添加SortRowsMeta到转换中
        StepMeta sortRowsMetaStep = new StepMeta(sortRowsPluginId, "排序记录", sortRows);
        // 给步骤添加在spoon工具中的显示位置
        sortRowsMetaStep.setDraw(true);
        sortRowsMetaStep.setLocation(480, 384);
        transMeta.addStep(sortRowsMetaStep);
        //******************************************************************

        //******************************************************************
        // 第三步分组
        GroupByMeta groupBy = new GroupByMeta();
        groupBy.setPassAllRows(false);
        groupBy.setAggregateIgnored(false);
        groupBy.setDirectory("%%java.io.tmpdir%%");
        groupBy.setPrefix("grp");
        groupBy.setAddingLineNrInGroup(false);
        groupBy.setAlwaysGivingBackOneRow(false);
        groupBy.setGroupField(new String[] {});
        groupBy.setAggregateField(new String[] { "total" });
        groupBy.setSubjectField(new String[] { "total" });
        groupBy.setAggregateType(new int[] { 6 });
        groupBy.setValueField(new String[] { "" });
        String groupByPluginId = registry.getPluginId(StepPluginType.class, groupBy);
        // 添加GroupByMeta到转换中
        StepMeta groupByMetaStep = new StepMeta(groupByPluginId, "分组", groupBy);
        // 给步骤添加在spoon工具中的显示位置
        groupByMetaStep.setDraw(true);
        groupByMetaStep.setLocation(688, 384);
        transMeta.addStep(groupByMetaStep);
        //******************************************************************

        //******************************************************************
        // 第四步设置数据总数变量
        SetVariableMeta setVariable = new SetVariableMeta();
        setVariable.setFieldName(new String[] { "total" });
        setVariable.setVariableName(new String[] { "TOTAL" });
        setVariable.setVariableType(new int[] { 3 });
        setVariable.setDefaultValue(new String[] { "0" });
        String setVariablePluginId = registry.getPluginId(StepPluginType.class, setVariable);
        // 添加SetVariableMeta到转换中
        StepMeta setVariableMetaStep = new StepMeta(setVariablePluginId, "设置数据总数变量", setVariable);
        // 给步骤添加在spoon工具中的显示位置
        setVariableMetaStep.setDraw(true);
        setVariableMetaStep.setLocation(608, 336);
        transMeta.addStep(setVariableMetaStep);
        //******************************************************************
        //******************************************************************
        //添加HOP
        for (StepMeta stepMeta : totalTableInputMetaStepList) {
            transMeta.addTransHop(new TransHopMeta(stepMeta, sortRowsMetaStep));
        }
        transMeta.addTransHop(new TransHopMeta(sortRowsMetaStep, groupByMetaStep));
        transMeta.addTransHop(new TransHopMeta(groupByMetaStep, setVariableMetaStep));
        //******************************************************************
        return transMeta;
    }

    /**
     * 创建计算分页转换流程
     * @param name 名称
     * @param platformDatabaseMeta 数据中台数据库
     * @return 计算分页转换流程
     */
    public static TransMeta creatQueryPageTrans(String name, DatabaseMeta platformDatabaseMeta) {
        //******************************************************************
        // 构建TransMeta基本信息
        TransMeta transMeta = new TransMeta();
        // 设置转化的名称
        transMeta.setName(name);
        // 添加转换的数据库连接
        transMeta.addDatabase(platformDatabaseMeta);
        // registry是给每个步骤生成一个标识Id用
        PluginRegistry registry = PluginRegistry.getInstance();
        //******************************************************************

        //******************************************************************
        // 第三步计算分页列表
        TableInputMeta sourceTableInput = new TableInputMeta();
        // 给表输入添加一个DatabaseMeta连接数据库
        sourceTableInput.setDatabaseMeta(platformDatabaseMeta);
        sourceTableInput.setSQL("select page, (page -1)*${LIMIT} as offset from page where page <= (select case when MOD(${TOTAL},${LIMIT}) = 0 then ${TOTAL}/${LIMIT} else ${TOTAL}/${LIMIT} + 1 end from dual)");
        // 替换SQL里面的变量
        sourceTableInput.setVariableReplacementActive(true);
        String sourceTableInputPluginId = registry.getPluginId(StepPluginType.class, sourceTableInput);
        // 添加TableInputMeta到转换中
        StepMeta sourceTableInputMetaStep = new StepMeta(sourceTableInputPluginId, "计算分页列表", sourceTableInput);
        // 给步骤添加在spoon工具中的显示位置
        sourceTableInputMetaStep.setDraw(true);
        sourceTableInputMetaStep.setLocation(736, 336);
        transMeta.addStep(sourceTableInputMetaStep);
        //******************************************************************

        //******************************************************************
        // 第四步复制记录到记过步骤
        RowsToResultMeta rowsToResult = new RowsToResultMeta();
        String rowsToResultPluginId = registry.getPluginId(StepPluginType.class, rowsToResult);
        // 添加TableInputMeta到转换中
        StepMeta rowsToResultMetaStep = new StepMeta(rowsToResultPluginId, "复制记录到结果", rowsToResult);
        // 给步骤添加在spoon工具中的显示位置
        rowsToResultMetaStep.setDraw(true);
        rowsToResultMetaStep.setLocation(912, 336);
        transMeta.addStep(rowsToResultMetaStep);
        //******************************************************************

        //******************************************************************
        //添加HOP
        transMeta.addTransHop(new TransHopMeta(sourceTableInputMetaStep, rowsToResultMetaStep));
        //******************************************************************

        return transMeta;
    }

    /**
     * 创建循环分页执行工作流程
     * @param abstractRepository 资源库
     * @param name 名称
     * @return
     * @throws Exception
     */
    public static JobMeta createLoopExecuteJob(AbstractRepository abstractRepository, String name,
                                               String directoryPath, String setPageValueTransName,
                                               String executeByPageTransName) throws Exception {
        //******************************************************************
        // 构建JobMeta基本信息
        JobMeta jobMeta = new JobMeta();
        // 设置转化的名称
        jobMeta.setName(name);
        // 设置工作状态
        jobMeta.setJobstatus(0);
        //******************************************************************

        //******************************************************************
        // 第一步创建作业开始节点
        JobEntryCopy start = new JobEntryCopy(createJobEntryStart());
        start.setDrawn();
        start.setLocation(208, 304);
        jobMeta.addJobEntry(start);
        //******************************************************************

        //******************************************************************
        // 第二步设置值节点
        JobEntryCopy setValues = new JobEntryCopy(createJobEntryTrans(abstractRepository, directoryPath, setPageValueTransName));
        // 设置job中的转换名称
        setValues.setName(setPageValueTransName);
        setValues.setDrawn(true);
        // 这个一定要加，不然会报错空指针异常
        setValues.setLocation(408, 304);
        jobMeta.addJobEntry(setValues);
        //******************************************************************

        //******************************************************************
        // 第三步循环分页执行节点
        JobEntryCopy executeByPage = new JobEntryCopy(createJobEntryTrans(abstractRepository, directoryPath, executeByPageTransName));
        // 设置job中的转换名称
        executeByPage.setName(executeByPageTransName);
        executeByPage.setDrawn(true);
        // 这个一定要加，不然会报错空指针异常
        executeByPage.setLocation(608, 304);
        jobMeta.addJobEntry(executeByPage);
        //******************************************************************

        //******************************************************************
        // 第四步创建成功节点
        JobEntryCopy success = new JobEntryCopy(createJobEntrySuccess());
        success.setDrawn();
        success.setLocation(808, 304);
        jobMeta.addJobEntry(success);
        //******************************************************************

        //******************************************************************
        // 创建节点连接
        jobMeta.addJobHop(new JobHopMeta(start, setValues));
        jobMeta.addJobHop(new JobHopMeta(setValues, executeByPage));
        jobMeta.addJobHop(new JobHopMeta(executeByPage, success));
        //******************************************************************
        return jobMeta;
    }

    /**
     * 创建设置值转换流程
     * @param name 名称
     * @return 设置值转换流程
     */
    public static TransMeta createSetValuesTrans(String name) {
        //******************************************************************
        // 构建TransMeta基本信息
        TransMeta transMeta = new TransMeta();
        // 设置转化的名称
        transMeta.setName(name);
        // registry是给每个步骤生成一个标识Id用
        PluginRegistry registry = PluginRegistry.getInstance();
        //******************************************************************

        //******************************************************************
        // 第一个获取分页字段值步骤
        RowsFromResultMeta rowsFromResult = new RowsFromResultMeta();
        rowsFromResult.setFieldname(new String[] { "page", "offset" });
        rowsFromResult.setType(new int[]{ 5, 5 });
        rowsFromResult.setPrecision(new int[] { 0, 0 });
        rowsFromResult.setLength(new int[] { 10, 10 });
        // 添加RowsFromResultMeta到转换中
        StepMeta rowsFromResultStepMeta = new StepMeta("从结果获取分页相关字段值", rowsFromResult);
        // 给步骤添加在spoon工具中的显示位置
        rowsFromResultStepMeta.setDraw(true);
        rowsFromResultStepMeta.setLocation(352, 272);
        transMeta.addStep(rowsFromResultStepMeta);
        //******************************************************************

        //******************************************************************
        // 第二个设置分页字段变量步骤
        SetVariableMeta setVariable = new SetVariableMeta();
        setVariable.setFieldName(new String[] { "page", "offset" });
        setVariable.setVariableName(new String[] { "PAGE", "OFFSET" });
        setVariable.setVariableType(new int[] { 3, 3 });
        setVariable.setDefaultValue(new String[] { "0", "0" });
        // 添加SetVariableMeta到转换中
        StepMeta setVariableStepMeta = new StepMeta("设置分页相关字段变量", setVariable);
        // 给步骤添加在spoon工具中的显示位置
        setVariableStepMeta.setDraw(true);
        setVariableStepMeta.setLocation(560, 272);
        transMeta.addStep(setVariableStepMeta);
        //******************************************************************

        //******************************************************************
        //添加HOP
        transMeta.addTransHop(new TransHopMeta(rowsFromResultStepMeta, setVariableStepMeta));
        //******************************************************************
        return transMeta;
    }

    /**
     * 创建同步分页执行转换流程
     * @param name 名称
     * @param sourceDatabaseMeta 源数据库
     * @param targetDatabaseMeta 目标数据库
     * @param etlSql 同步SQL
     * @param targetSchemaName 目标schema名称
     * @param targetTableName 目标表名称
     * @param commitSize 批量提交个数
     * @param fieldList 字段列表
     * @return
     */
    public static TransMeta createExecuteSyncByPageTrans(String name, DatabaseMeta sourceDatabaseMeta,
                                                DatabaseMeta targetDatabaseMeta, String etlSql,
                                                String targetSchemaName, String targetTableName, int commitSize, List<String> fieldList) {
        //******************************************************************
        // 构建TransMeta基本信息
        TransMeta transMeta = new TransMeta();
        // 设置转化的名称
        transMeta.setName(name);
        // 添加转换的数据库连接
        transMeta.addDatabase(sourceDatabaseMeta);
        transMeta.addDatabase(targetDatabaseMeta);
        // registry是给每个步骤生成一个标识Id用
        PluginRegistry registry = PluginRegistry.getInstance();
        //******************************************************************

        //******************************************************************
        // 第一个获取变量步骤
        GetVariableMeta getVariable = new GetVariableMeta();
        GetVariableMeta.FieldDefinition fieldDefinition = new GetVariableMeta.FieldDefinition();
        fieldDefinition.setFieldName("PAGE");
        fieldDefinition.setVariableString("${PAGE}");
        fieldDefinition.setFieldType(5);
        fieldDefinition.setFieldFormat("");
        fieldDefinition.setCurrency("");
        fieldDefinition.setDecimal("");
        fieldDefinition.setGroup("");
        fieldDefinition.setFieldLength(10);
        fieldDefinition.setFieldPrecision(0);
        fieldDefinition.setTrimType(0);
        GetVariableMeta.FieldDefinition startFieldDefinition = new GetVariableMeta.FieldDefinition();
        startFieldDefinition.setFieldName("OFFSET");
        startFieldDefinition.setVariableString("${OFFSET}");
        startFieldDefinition.setFieldType(5);
        startFieldDefinition.setFieldFormat("");
        startFieldDefinition.setCurrency("");
        startFieldDefinition.setDecimal("");
        startFieldDefinition.setGroup("");
        startFieldDefinition.setFieldLength(10);
        startFieldDefinition.setFieldPrecision(0);
        startFieldDefinition.setTrimType(0);
        getVariable.setFieldDefinitions(new GetVariableMeta.FieldDefinition[] { fieldDefinition, startFieldDefinition });
        String getVariablePluginId = registry.getPluginId(StepPluginType.class, getVariable);
        // 添加GetVariableMeta到转换中
        StepMeta getVariableMetaStep = new StepMeta(getVariablePluginId, "获取变量", getVariable);
        // 给步骤添加在spoon工具中的显示位置
        getVariableMetaStep.setDraw(true);
        getVariableMetaStep.setLocation(288, 352);
        transMeta.addStep(getVariableMetaStep);
        //******************************************************************

        //******************************************************************
        // 第二个源表输入步骤
        TableInputMeta sourceTableInput = new TableInputMeta();
        // 给表输入添加一个DatabaseMeta连接数据库
        sourceTableInput.setDatabaseMeta(sourceDatabaseMeta);
        sourceTableInput.setSQL(etlSql);
        // 替换SQL里面的变量
        sourceTableInput.setVariableReplacementActive(true);
        String sourceTableInputPluginId = registry.getPluginId(StepPluginType.class, sourceTableInput);
        // 添加TableInputMeta到转换中
        StepMeta sourceTableInputMetaStep = new StepMeta(sourceTableInputPluginId, "源表输入", sourceTableInput);
        // 给步骤添加在spoon工具中的显示位置
        sourceTableInputMetaStep.setDraw(true);
        sourceTableInputMetaStep.setLocation(488, 352);
        transMeta.addStep(sourceTableInputMetaStep);
        //******************************************************************

        //******************************************************************
        // 第三个目标表输出步骤
        TableOutputMeta targetTableOutput = new TableOutputMeta();
        // 给表输入添加一个DatabaseMeta连接数据库
        targetTableOutput.setDatabaseMeta(targetDatabaseMeta);
        targetTableOutput.setSchemaName(targetSchemaName);
        targetTableOutput.setTableName(targetTableName);
        targetTableOutput.setCommitSize(commitSize);
        targetTableOutput.setUseBatchUpdate(true);
        targetTableOutput.setSpecifyFields(true);
        targetTableOutput.setFieldDatabase(fieldList.toArray(new String[fieldList.size()]));
        targetTableOutput.setFieldStream(fieldList.toArray(new String[fieldList.size()]));
        String targetTableOutputPluginId = registry.getPluginId(StepPluginType.class, targetTableOutput);
        // 添加TableOutputMeta到转换中
        StepMeta targetTableOutputMetaStep = new StepMeta(targetTableOutputPluginId, "目标表输出", targetTableOutput);
        // 给步骤添加在spoon工具中的显示位置
        targetTableOutputMetaStep.setDraw(true);
        targetTableOutputMetaStep.setLocation(688, 352);
        transMeta.addStep(targetTableOutputMetaStep);
        //******************************************************************

        //******************************************************************
        //添加HOP
        transMeta.addTransHop(new TransHopMeta(getVariableMetaStep, sourceTableInputMetaStep));
        transMeta.addTransHop(new TransHopMeta(sourceTableInputMetaStep, targetTableOutputMetaStep));
        //******************************************************************
        return transMeta;
    }

    /**
     * 创建接口同步分页执行转换流程
     * @param name 名称
     * @param targetDatabaseMeta 目标数据库
     * @param targetSchemaName 目标schema名称
     * @param targetTableName 目标表名称
     * @param commitSize 批量提交个数
     * @param fieldList 字段列表
     * @return
     */
    public static TransMeta createInterfaceExecuteByPageTrans(String name, DatabaseMeta targetDatabaseMeta,
                                                              String targetSchemaName, String targetTableName, int commitSize,
                                                              List<String> fieldList, List<String> fieldTypeList, List<String> fieldFormatList) {
        //******************************************************************
        // 构建TransMeta基本信息
        TransMeta transMeta = new TransMeta();
        // 设置转化的名称
        transMeta.setName(name);
        // 添加转换的数据库连接
        transMeta.addDatabase(targetDatabaseMeta);
        // registry是给每个步骤生成一个标识Id用
        PluginRegistry registry = PluginRegistry.getInstance();
        //******************************************************************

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
        rowGeneratorMetaStep.setLocation(112, 304);
        transMeta.addStep(rowGeneratorMetaStep);
        //******************************************************************

        //******************************************************************
        // 第二个获取变量步骤
        GetVariableMeta getVariable = new GetVariableMeta();
        GetVariableMeta.FieldDefinition fieldDefinition = new GetVariableMeta.FieldDefinition();
        fieldDefinition.setFieldName("PAGE");
        fieldDefinition.setVariableString("${PAGE}");
        fieldDefinition.setFieldType(5);
        fieldDefinition.setFieldFormat("");
        fieldDefinition.setCurrency("");
        fieldDefinition.setDecimal("");
        fieldDefinition.setGroup("");
        fieldDefinition.setFieldLength(10);
        fieldDefinition.setFieldPrecision(0);
        fieldDefinition.setTrimType(0);
        GetVariableMeta.FieldDefinition startFieldDefinition = new GetVariableMeta.FieldDefinition();
        startFieldDefinition.setFieldName("OFFSET");
        startFieldDefinition.setVariableString("${OFFSET}");
        startFieldDefinition.setFieldType(5);
        startFieldDefinition.setFieldFormat("");
        startFieldDefinition.setCurrency("");
        startFieldDefinition.setDecimal("");
        startFieldDefinition.setGroup("");
        startFieldDefinition.setFieldLength(10);
        startFieldDefinition.setFieldPrecision(0);
        startFieldDefinition.setTrimType(0);
        getVariable.setFieldDefinitions(new GetVariableMeta.FieldDefinition[] { fieldDefinition, startFieldDefinition });
        String getVariablePluginId = registry.getPluginId(StepPluginType.class, getVariable);
        // 添加GetVariableMeta到转换中
        StepMeta getVariableMetaStep = new StepMeta(getVariablePluginId, "获取变量", getVariable);
        // 给步骤添加在spoon工具中的显示位置
        getVariableMetaStep.setDraw(true);
        getVariableMetaStep.setLocation(224, 304);
        transMeta.addStep(getVariableMetaStep);
        //******************************************************************

        //******************************************************************
        // 第三步请求参数生成
        ScriptValuesMetaMod scriptValuesMod = new ScriptValuesMetaMod();
        scriptValuesMod.setCompatible(false);
        scriptValuesMod.setOptimizationLevel("9");
        ScriptValuesScript scriptValuesScript = new ScriptValuesScript();
        scriptValuesScript.setScriptType(0);
        scriptValuesScript.setScriptName("Script 1");
        scriptValuesScript.setScript("var base_url = getVariable('BASE_URL', '');\n" +
                "var limit = getVariable('LIMIT', 25);\n" +
                "var page = getVariable('PAGE', 0);\n" +
                "var curTime = getVariable('CUR_EXECUTE_TIME', '0');\n" +
                "var lastTime = getVariable('LAST_EXECUTE_TIME', '0');\n" +
                "var url = '/sweetData/model/' + getVariable('LINK_ID', '') + '/runScriptResult';\n" +
                "url = base_url + url;\n" +
                "var body = '{\"is_count\":0, \"page\":' + page + ',\"limit\":' + limit + ',\"curExecuteTime\":\"' + curTime + '\",\"lastExecuteTime\":\"' + lastTime + '\"}';");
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
        scriptValuesModMetaStep.setLocation(384, 304);
        transMeta.addStep(scriptValuesModMetaStep);
        //******************************************************************

        //******************************************************************
        // 第四步请求同步数据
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
        restMetaStep.setLocation(528, 304);
        transMeta.addStep(restMetaStep);
        //******************************************************************

        //******************************************************************
        // 第五步响应参数解释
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
        jsonInputMetaStep.setLocation(672, 304);
        transMeta.addStep(jsonInputMetaStep);
        //******************************************************************

        //******************************************************************
        // 第六个目标表输出步骤
        TableOutputMeta targetTableOutput = new TableOutputMeta();
        // 给表输入添加一个DatabaseMeta连接数据库
        targetTableOutput.setDatabaseMeta(targetDatabaseMeta);
        targetTableOutput.setSchemaName(targetSchemaName);
        targetTableOutput.setTableName(targetTableName);
        targetTableOutput.setCommitSize(commitSize);
        targetTableOutput.setUseBatchUpdate(true);
        targetTableOutput.setSpecifyFields(true);
        targetTableOutput.setFieldDatabase(fieldList.toArray(new String[fieldList.size()]));
        targetTableOutput.setFieldStream(fieldList.toArray(new String[fieldList.size()]));
        String targetTableOutputPluginId = registry.getPluginId(StepPluginType.class, targetTableOutput);
        // 添加TableOutputMeta到转换中
        StepMeta targetTableOutputMetaStep = new StepMeta(targetTableOutputPluginId, "目标表输出", targetTableOutput);
        // 给步骤添加在spoon工具中的显示位置
        targetTableOutputMetaStep.setDraw(true);
        targetTableOutputMetaStep.setLocation(784, 304);
        transMeta.addStep(targetTableOutputMetaStep);
        //******************************************************************

        //******************************************************************
        //添加HOP
        transMeta.addTransHop(new TransHopMeta(rowGeneratorMetaStep, getVariableMetaStep));
        transMeta.addTransHop(new TransHopMeta(getVariableMetaStep, scriptValuesModMetaStep));
        transMeta.addTransHop(new TransHopMeta(scriptValuesModMetaStep, restMetaStep));
        transMeta.addTransHop(new TransHopMeta(restMetaStep, jsonInputMetaStep));
        transMeta.addTransHop(new TransHopMeta(jsonInputMetaStep, targetTableOutputMetaStep));
        //******************************************************************
        return transMeta;
    }

    public static TransMeta createExecuteValidateByPageTrans(String name,
                                                             DatabaseMeta validateDatabaseMeta,
                                                             DatabaseMeta validateSuccessDatabaseMeta,
                                                             String validateSuccessTableSchema, String validateSuccessTableName,
                                                             DatabaseMeta validateFailedDatabaseMeta,
                                                             String validateFailedTableSchema, String validateFailedTableName,
                                                             String sql, List<String> fieldList, List<FieldValidation> fieldValidationList, int commitSize) {
        //******************************************************************
        // 构建TransMeta基本信息
        TransMeta transMeta = new TransMeta();
        // 设置转化的名称
        transMeta.setName(name);
        // 添加转换的数据库连接
        transMeta.addDatabase(validateDatabaseMeta);
        transMeta.addDatabase(validateSuccessDatabaseMeta);
        transMeta.addDatabase(validateFailedDatabaseMeta);
        // registry是给每个步骤生成一个标识Id用
        PluginRegistry registry = PluginRegistry.getInstance();
        //******************************************************************

        //******************************************************************
        // 第一个获取变量步骤
        GetVariableMeta getVariable = new GetVariableMeta();
        GetVariableMeta.FieldDefinition fieldDefinition = new GetVariableMeta.FieldDefinition();
        fieldDefinition.setFieldName("PAGE");
        fieldDefinition.setVariableString("${PAGE}");
        fieldDefinition.setFieldType(5);
        fieldDefinition.setFieldFormat("");
        fieldDefinition.setCurrency("");
        fieldDefinition.setDecimal("");
        fieldDefinition.setGroup("");
        fieldDefinition.setFieldLength(10);
        fieldDefinition.setFieldPrecision(0);
        fieldDefinition.setTrimType(0);
        GetVariableMeta.FieldDefinition startFieldDefinition = new GetVariableMeta.FieldDefinition();
        startFieldDefinition.setFieldName("OFFSET");
        startFieldDefinition.setVariableString("${OFFSET}");
        startFieldDefinition.setFieldType(5);
        startFieldDefinition.setFieldFormat("");
        startFieldDefinition.setCurrency("");
        startFieldDefinition.setDecimal("");
        startFieldDefinition.setGroup("");
        startFieldDefinition.setFieldLength(10);
        startFieldDefinition.setFieldPrecision(0);
        startFieldDefinition.setTrimType(0);
        getVariable.setFieldDefinitions(new GetVariableMeta.FieldDefinition[] { fieldDefinition, startFieldDefinition });
        String getVariablePluginId = registry.getPluginId(StepPluginType.class, getVariable);
        // 添加GetVariableMeta到转换中
        StepMeta getVariableMetaStep = new StepMeta(getVariablePluginId, "获取变量", getVariable);
        // 给步骤添加在spoon工具中的显示位置
        getVariableMetaStep.setDraw(true);
        getVariableMetaStep.setLocation(176, 272);
        transMeta.addStep(getVariableMetaStep);
        //******************************************************************

        //******************************************************************
        // 第二个源表输入步骤
        TableInputMeta sourceTableInput = new TableInputMeta();
        // 给表输入添加一个DatabaseMeta连接数据库
        sourceTableInput.setDatabaseMeta(validateDatabaseMeta);
        sourceTableInput.setSQL(sql);
        // 替换SQL里面的变量
        sourceTableInput.setVariableReplacementActive(true);
        String sourceTableInputPluginId = registry.getPluginId(StepPluginType.class, sourceTableInput);
        // 添加TableInputMeta到转换中
        StepMeta sourceTableInputMetaStep = new StepMeta(sourceTableInputPluginId, "校验表表输入", sourceTableInput);
        // 给步骤添加在spoon工具中的显示位置
        sourceTableInputMetaStep.setDraw(true);
        sourceTableInputMetaStep.setLocation(384, 272);
        transMeta.addStep(sourceTableInputMetaStep);
        //******************************************************************

        //******************************************************************
        // 第三个数据表校验字段设置
        ValidatorMeta validator = new ValidatorMeta();
        // 基础配置
        validator.setValidatingAll(true);
        validator.setConcatenatingErrors(true);
        validator.setConcatenationSeparator("|");
        // 字段校验
        List<Validation> validationList = new ArrayList<>();
        fieldValidationList.forEach(fieldValidation -> {
            Validation validation = new Validation();
            BeanUtil.copyProperties(fieldValidation, validation, new CopyOptions().setIgnoreNullValue(true));
            validationList.add(validation);
        });

//        validation.setName("校验名称不为空");
//        validation.setFieldName("name");
//        validation.setErrorCode("001");
//        validation.setErrorDescription("名称不能为空");
//        validation.setNullAllowed(false);
//
//        validationList.add(validation);
        validator.setValidations(validationList);

        String validatorPluginId = registry.getPluginId(StepPluginType.class, validator);
        // 添加ValidatorMeta到转换中
        StepMeta validatorMetaStep = new StepMeta(validatorPluginId, "数据检验", validator);
        // 给步骤添加在spoon工具中的显示位置
        validatorMetaStep.setDraw(true);
        validatorMetaStep.setLocation(576, 272);
        transMeta.addStep(validatorMetaStep);
        //******************************************************************

        //******************************************************************
        // 第四个正确数据表输出
        TableOutputMeta validateSuccessTableOutput = new TableOutputMeta();
        // 给表输入添加一个DatabaseMeta连接数据库
        validateSuccessTableOutput.setDatabaseMeta(validateSuccessDatabaseMeta);
        validateSuccessTableOutput.setSchemaName(validateSuccessTableSchema);
        validateSuccessTableOutput.setTableName(validateSuccessTableName);
        validateSuccessTableOutput.setCommitSize(commitSize);
        validateSuccessTableOutput.setUseBatchUpdate(true);
        validateSuccessTableOutput.setSpecifyFields(true);
        validateSuccessTableOutput.setFieldDatabase(fieldList.toArray(new String[fieldList.size()]));
        validateSuccessTableOutput.setFieldStream(fieldList.toArray(new String[fieldList.size()]));
        String validateSuccessTableOutputPluginId = registry.getPluginId(StepPluginType.class, validateSuccessTableOutput);
        // 添加TableOutputMeta到转换中
        StepMeta validateSuccessTableOutputMetaStep = new StepMeta(validateSuccessTableOutputPluginId, "正确数据表输出", validateSuccessTableOutput);
        // 给步骤添加在spoon工具中的显示位置
        validateSuccessTableOutputMetaStep.setDraw(true);
        validateSuccessTableOutputMetaStep.setLocation(928, 208);
        transMeta.addStep(validateSuccessTableOutputMetaStep);
        //******************************************************************

        //******************************************************************
        // 第五个错误数据表输出
        TableOutputMeta validateFailedTableOutput = new TableOutputMeta();
        // 给表输入添加一个DatabaseMeta连接数据库
        validateFailedTableOutput.setDatabaseMeta(validateFailedDatabaseMeta);
        validateFailedTableOutput.setSchemaName(validateFailedTableSchema);
        validateFailedTableOutput.setTableName(validateFailedTableName);
        validateFailedTableOutput.setCommitSize(commitSize);
        validateFailedTableOutput.setUseBatchUpdate(true);
        validateFailedTableOutput.setSpecifyFields(true);
        // 添加错误字段
        List<String> newFieldList = new ArrayList<>();
        for (String field : fieldList) {
            newFieldList.add(field);
        }
        newFieldList.add("errorCount");
        newFieldList.add("errorMsg");
        newFieldList.add("errorField");
        newFieldList.add("errorCode");
        validateFailedTableOutput.setFieldDatabase(newFieldList.toArray(new String[newFieldList.size()]));
        validateFailedTableOutput.setFieldStream(newFieldList.toArray(new String[newFieldList.size()]));
        String validateFailedTableOutputPluginId = registry.getPluginId(StepPluginType.class, validateFailedTableOutput);
        // 添加TableOutputMeta到转换中
        StepMeta validateFailedTableOutputMetaStep = new StepMeta(validateFailedTableOutputPluginId, "错误数据表输出", validateFailedTableOutput);
        // 给步骤添加在spoon工具中的显示位置
        validateFailedTableOutputMetaStep.setDraw(true);
        validateFailedTableOutputMetaStep.setLocation(928, 320);
        transMeta.addStep(validateFailedTableOutputMetaStep);
        //******************************************************************

        //******************************************************************
        //添加错误处理
        StepErrorMeta stepError = new StepErrorMeta(null, validatorMetaStep, validateFailedTableOutputMetaStep,
                "errorCount", "errorMsg", "errorField", "errorCode");
        stepError.setEnabled(true);
        validatorMetaStep.setStepErrorMeta(stepError);
        validateFailedTableOutputMetaStep.setStepErrorMeta(stepError);
        //******************************************************************

        //******************************************************************
        //添加HOP
        transMeta.addTransHop(new TransHopMeta(getVariableMetaStep, sourceTableInputMetaStep));
        transMeta.addTransHop(new TransHopMeta(sourceTableInputMetaStep, validatorMetaStep));
        transMeta.addTransHop(new TransHopMeta(validatorMetaStep, validateSuccessTableOutputMetaStep));
        transMeta.addTransHop(new TransHopMeta(validatorMetaStep, validateFailedTableOutputMetaStep));
        //******************************************************************
        return transMeta;
    }

    public static TransMeta createExecuteIndicatorByPageTrans(String name,
                                                             DatabaseMeta platformDatabaseMeta,
                                                             String validateSuccessTableSchema, String validateSuccessTableName,
                                                             String validateFailedTableSchema, String validateFailedTableName,
                                                             int commitSize, List<String> pkFieldList, List<String> fieldList, List<DiScriptIndicatorRuleDTO> diScriptIndicatorRuleDTOList) throws Exception {
        DataBaseProviderService dataBaseProviderService = SpringContextHolder.getBean(DataBaseProviderService.class);
        //******************************************************************
        // 构建TransMeta基本信息
        TransMeta transMeta = new TransMeta();
        // 设置转化的名称
        transMeta.setName(name);
        // 添加转换的数据库连接
        transMeta.addDatabase(platformDatabaseMeta);
        // registry是给每个步骤生成一个标识Id用
        PluginRegistry registry = PluginRegistry.getInstance();
        //******************************************************************

        //******************************************************************
        // 第一个获取变量步骤
        GetVariableMeta getVariable = new GetVariableMeta();
        GetVariableMeta.FieldDefinition fieldDefinition = new GetVariableMeta.FieldDefinition();
        fieldDefinition.setFieldName("PAGE");
        fieldDefinition.setVariableString("${PAGE}");
        fieldDefinition.setFieldType(5);
        fieldDefinition.setFieldFormat("");
        fieldDefinition.setCurrency("");
        fieldDefinition.setDecimal("");
        fieldDefinition.setGroup("");
        fieldDefinition.setFieldLength(10);
        fieldDefinition.setFieldPrecision(0);
        fieldDefinition.setTrimType(0);
        GetVariableMeta.FieldDefinition startFieldDefinition = new GetVariableMeta.FieldDefinition();
        startFieldDefinition.setFieldName("OFFSET");
        startFieldDefinition.setVariableString("${OFFSET}");
        startFieldDefinition.setFieldType(5);
        startFieldDefinition.setFieldFormat("");
        startFieldDefinition.setCurrency("");
        startFieldDefinition.setDecimal("");
        startFieldDefinition.setGroup("");
        startFieldDefinition.setFieldLength(10);
        startFieldDefinition.setFieldPrecision(0);
        startFieldDefinition.setTrimType(0);
        getVariable.setFieldDefinitions(new GetVariableMeta.FieldDefinition[] { fieldDefinition, startFieldDefinition });
        String getVariablePluginId = registry.getPluginId(StepPluginType.class, getVariable);
        // 添加GetVariableMeta到转换中
        StepMeta getVariableMetaStep = new StepMeta(getVariablePluginId, "获取变量", getVariable);
        // 给步骤添加在spoon工具中的显示位置
        getVariableMetaStep.setDraw(true);
        getVariableMetaStep.setLocation(176, 192);
        transMeta.addStep(getVariableMetaStep);
        //******************************************************************

        //******************************************************************
        // 第二个源表输入步骤
        int i = 1;
        List<StepMeta> lastValidatorMetaStepList = new ArrayList<>();
        for (DiScriptIndicatorRuleDTO ruleDTO : diScriptIndicatorRuleDTOList) {
            DatabaseMeta databaseMeta = new DatabaseMeta(dataBaseProviderService.getDataBaseXml(ruleDTO.getRuleDatasource()));
            transMeta.addDatabase(databaseMeta);
            //******************************************************************
            // 源表输入步骤
            TableInputMeta sourceTableInput = new TableInputMeta();
            // 给表输入添加一个DatabaseMeta连接数据库
            sourceTableInput.setDatabaseMeta(databaseMeta);
            sourceTableInput.setSQL(ruleDTO.getPageSql());
            // 替换SQL里面的变量
            sourceTableInput.setVariableReplacementActive(true);
            String sourceTableInputPluginId = registry.getPluginId(StepPluginType.class, sourceTableInput);
            // 添加TableInputMeta到转换中
            StepMeta sourceTableInputMetaStep = new StepMeta(sourceTableInputPluginId, "校验表表输入" + i, sourceTableInput);
            // 给步骤添加在spoon工具中的显示位置
            sourceTableInputMetaStep.setDraw(true);
            sourceTableInputMetaStep.setLocation(304, 192 + (i-1)*208);
            transMeta.addStep(sourceTableInputMetaStep);
            transMeta.addTransHop(new TransHopMeta(getVariableMetaStep, sourceTableInputMetaStep));
            //******************************************************************

            //******************************************************************
            // 空操作
            DummyTransMeta dummyTrans = new DummyTransMeta();
            String dummyTransPluginId = registry.getPluginId(StepPluginType.class, dummyTrans);
            // 添加InsertUpdateMeta到转换中
            StepMeta dummyTransMetaStep = new StepMeta(dummyTransPluginId, "空操作" + i, dummyTrans);
            // 给步骤添加在spoon工具中的显示位置
            dummyTransMetaStep.setDraw(true);
            dummyTransMetaStep.setLocation(416, 96 + (i-1)*208);
            transMeta.addStep(dummyTransMetaStep);
            //******************************************************************

            //******************************************************************
            // 数据表校验字段设置
            LinkedList<List<FieldValidation>> fieldValidationLinkedList = ruleDTO.getFieldValidationList();
            StepMeta preValidatorMetaStep = null;
            for (int j = 0; j < fieldValidationLinkedList.size(); j++) {
                List<FieldValidation> fieldValidationList = fieldValidationLinkedList.get(j);
                ValidatorMeta validator = new ValidatorMeta();
                // 基础配置
                validator.setValidatingAll(true);
                validator.setConcatenatingErrors(true);
                validator.setConcatenationSeparator("|");
                // 字段校验
                List<Validation> validationList = new ArrayList<>();
                fieldValidationList.forEach(fieldValidation -> {
                    Validation validation = new Validation();
                    BeanUtil.copyProperties(fieldValidation, validation, new CopyOptions().setIgnoreNullValue(true));
                    validationList.add(validation);
                });
                validator.setValidations(validationList);

                String validatorPluginId = registry.getPluginId(StepPluginType.class, validator);
                // 添加ValidatorMeta到转换中
                StepMeta validatorMetaStep = new StepMeta(validatorPluginId, "数据检验" + i + "-" + j, validator);
                // 给步骤添加在spoon工具中的显示位置
                validatorMetaStep.setDraw(true);
                validatorMetaStep.setLocation(416 + j*128, 192 + (i-1)*208);
                transMeta.addStep(validatorMetaStep);
                if (j == 0) {
                    // 源表输入步骤连接第一个校验节点
                    transMeta.addTransHop(new TransHopMeta(sourceTableInputMetaStep, validatorMetaStep));

                    // 当前节点连接到空操作
                    StepErrorMeta stepError = new StepErrorMeta(null, validatorMetaStep, dummyTransMetaStep,
                            "errorCount", "errorMsg", "errorField", "errorCode");
                    stepError.setEnabled(true);
                    validatorMetaStep.setStepErrorMeta(stepError);
                    dummyTransMetaStep.setStepErrorMeta(stepError);
                    transMeta.addTransHop(new TransHopMeta(validatorMetaStep, dummyTransMetaStep));
                } else if (j == fieldValidationLinkedList.size() - 1) {
                    // 上一个节点连接最后一个校验节点
                    transMeta.addTransHop(new TransHopMeta(preValidatorMetaStep, validatorMetaStep));

                    // 最后一个校验节点连接到空操作
                    transMeta.addTransHop(new TransHopMeta(validatorMetaStep, dummyTransMetaStep));
                    // 记录最后一个校验节点，用于后续连接
                    lastValidatorMetaStepList.add(validatorMetaStep);
                } else {
                    // 上一个节点连接当前校验节点
                    transMeta.addTransHop(new TransHopMeta(preValidatorMetaStep, validatorMetaStep));

                    // 当前节点连接到空操作
                    StepErrorMeta stepError = new StepErrorMeta(null, validatorMetaStep, dummyTransMetaStep,
                            "errorCount", "errorMsg", "errorField", "errorCode");
                    stepError.setEnabled(true);
                    validatorMetaStep.setStepErrorMeta(stepError);
                    dummyTransMetaStep.setStepErrorMeta(stepError);
                    transMeta.addTransHop(new TransHopMeta(validatorMetaStep, dummyTransMetaStep));
                }
                preValidatorMetaStep = validatorMetaStep;
            }
            //******************************************************************
            i++;
        }
        //******************************************************************

        //******************************************************************
        // 第四个获取当前时间
        SystemDataMeta systemData = new SystemDataMeta();
        systemData.setFieldName(new String[] {"update_time"});
        systemData.setFieldType(new SystemDataTypes[]{SystemDataTypes.TYPE_SYSTEM_INFO_SYSTEM_DATE});
        String systemDataPluginId = registry.getPluginId(StepPluginType.class, systemData);
        // 添加ValidatorMeta到转换中
        StepMeta systemDataMetaStep = new StepMeta(systemDataPluginId, "获取当前时间", systemData);
        // 给步骤添加在spoon工具中的显示位置
        systemDataMetaStep.setDraw(true);
        systemDataMetaStep.setLocation(656, 288);
        transMeta.addStep(systemDataMetaStep);
        //******************************************************************

        //******************************************************************
        // 第六个拆分字段
        FieldSplitterMeta fieldSplitter = new FieldSplitterMeta();
        fieldSplitter.setSplitField("errorCode");
        fieldSplitter.setDelimiter("$");
        fieldSplitter.setFieldName(new String[]{"indicator_id","rule_id","link_indicator_id","score"});
        fieldSplitter.setFieldType(new int[] {6, 6, 6, 1});
        String fieldSplitterPluginId = registry.getPluginId(StepPluginType.class, fieldSplitter);
        // 添加ValidatorMeta到转换中
        StepMeta fieldSplitterMetaStep = new StepMeta(fieldSplitterPluginId, "拆分错误编码字段", fieldSplitter);
        // 给步骤添加在spoon工具中的显示位置
        fieldSplitterMetaStep.setDraw(true);
        fieldSplitterMetaStep.setLocation(768, 288);
        transMeta.addStep(fieldSplitterMetaStep);
        //******************************************************************

        //******************************************************************
        // 第七个错误信息格式化
        ScriptValuesMetaMod scriptValuesMod = new ScriptValuesMetaMod();
        scriptValuesMod.setCompatible(false);
        scriptValuesMod.setOptimizationLevel("9");
        ScriptValuesScript scriptValuesScript = new ScriptValuesScript();
        scriptValuesScript.setScriptType(0);
        scriptValuesScript.setScriptName("Script 1");
        scriptValuesScript.setScript("var result = errorMsg.replace(/\\$\\{(\\w+)\\}/g, function(match, p1) {\n" +
                "  try {\n" +
                "    var p_index = java.util.Arrays.asList(rowMeta.getFieldNames()).indexOf(p1);\n" +
                "    return row[p_index] !== undefined ? row[p_index] : match;\n" +
                "  } catch(e) {\n" +
                "    return '';\n" +
                "  }\n" +
                "});");
        scriptValuesMod.setJSScripts(new ScriptValuesScript[]{scriptValuesScript});
        scriptValuesMod.setFieldname(new String[]{"result"});
        scriptValuesMod.setRename(new String[]{"format_errorMsg"});
        scriptValuesMod.setType(new int[] {2});
        scriptValuesMod.setLength(new int[] {-1});
        scriptValuesMod.setPrecision(new int[] {-1});
        scriptValuesMod.setReplace(new boolean[] {false});
        String scriptValuesModPluginId = registry.getPluginId(StepPluginType.class, scriptValuesMod);
        // 添加ScriptValuesMetaMod到转换中
        StepMeta scriptValuesModMetaStep = new StepMeta(scriptValuesModPluginId, "错误信息格式化", scriptValuesMod);
        // 给步骤添加在spoon工具中的显示位置
        scriptValuesModMetaStep.setDraw(true);
        scriptValuesModMetaStep.setLocation(864, 288);
        transMeta.addStep(scriptValuesModMetaStep);
        //******************************************************************

        //******************************************************************
        // 第八个错误数据表输出
        InsertUpdateMeta validateFailedInsertUpdate = new InsertUpdateMeta();
        String[] pkFieldConditionList = new String[pkFieldList.size()];
        Arrays.fill(pkFieldConditionList, "=");
        String[] pkFieldStream2 = new String[pkFieldList.size()];
        Arrays.fill(pkFieldStream2, "");
        // 给表输入添加一个DatabaseMeta连接数据库
        validateFailedInsertUpdate.setDatabaseMeta(platformDatabaseMeta);
        validateFailedInsertUpdate.setSchemaName(validateFailedTableSchema);
        validateFailedInsertUpdate.setTableName(validateFailedTableName);
        validateFailedInsertUpdate.setCommitSize(commitSize+"");
        validateFailedInsertUpdate.setUpdateBypassed(false);
        validateFailedInsertUpdate.setKeyStream(pkFieldList.toArray(new String[pkFieldList.size()]));
        validateFailedInsertUpdate.setKeyLookup(pkFieldList.toArray(new String[pkFieldList.size()]));
        validateFailedInsertUpdate.setKeyCondition(pkFieldConditionList);
        validateFailedInsertUpdate.setKeyStream2(pkFieldStream2);
        // 添加错误字段
        List<String> newFieldList = new ArrayList<>();
        for (String field : fieldList) {
            newFieldList.add(field);
        }
        newFieldList.add("errorCount");
        newFieldList.add("format_errorMsg");
        newFieldList.add("errorField");
        newFieldList.add("indicator_id");
        newFieldList.add("rule_id");
        newFieldList.add("link_indicator_id");
        newFieldList.add("score");
        newFieldList.add("update_time");
        validateFailedInsertUpdate.setUpdateLookup(newFieldList.toArray(new String[newFieldList.size()]));
        validateFailedInsertUpdate.setUpdateStream(newFieldList.toArray(new String[newFieldList.size()]));
        Boolean[] failedUpdateBoolArray = new Boolean[newFieldList.size()];
        Arrays.fill(failedUpdateBoolArray, true);
        validateFailedInsertUpdate.setUpdate(failedUpdateBoolArray);
        String validateFailedInsertUpdatePluginId = registry.getPluginId(StepPluginType.class, validateFailedInsertUpdate);
        // 添加InsertUpdateMeta到转换中
        StepMeta validateFailedInsertUpdateMetaStep = new StepMeta(validateFailedInsertUpdatePluginId, "错误数据插入/更新", validateFailedInsertUpdate);
        // 给步骤添加在spoon工具中的显示位置
        validateFailedInsertUpdateMetaStep.setDraw(true);
        validateFailedInsertUpdateMetaStep.setLocation(960, 288);
        transMeta.addStep(validateFailedInsertUpdateMetaStep);
        //******************************************************************

        //******************************************************************
        //添加错误处理
        for (StepMeta validatorMetaStep : lastValidatorMetaStepList) {
            StepErrorMeta stepError = new StepErrorMeta(null, validatorMetaStep, systemDataMetaStep,
                    "errorCount", "errorMsg", "errorField", "errorCode");
            stepError.setEnabled(true);
            validatorMetaStep.setStepErrorMeta(stepError);
            systemDataMetaStep.setStepErrorMeta(stepError);
        }
        //******************************************************************

        //******************************************************************
        //添加HOP
        for (StepMeta validatorMetaStep : lastValidatorMetaStepList) {
            transMeta.addTransHop(new TransHopMeta(validatorMetaStep, systemDataMetaStep));
        }
        transMeta.addTransHop(new TransHopMeta(systemDataMetaStep, fieldSplitterMetaStep));
        transMeta.addTransHop(new TransHopMeta(fieldSplitterMetaStep, scriptValuesModMetaStep));
        transMeta.addTransHop(new TransHopMeta(scriptValuesModMetaStep, validateFailedInsertUpdateMetaStep));
        //******************************************************************
        return transMeta;
    }

    /**
     * 创建工作开始节点
     * @return JobEntrySpecial
     */
    private static JobEntrySpecial createJobEntryStart() {
        JobEntrySpecial jobEntrySpecial = new JobEntrySpecial();
        jobEntrySpecial.setName("Start");
        jobEntrySpecial.setStart(true);
        return jobEntrySpecial;
    }

    /**
     * 创建工作成功节点
     * @return JobEntry
     */
    private static JobEntrySuccess createJobEntrySuccess() {
        JobEntrySuccess jobEntrySuccess = new JobEntrySuccess();
        jobEntrySuccess.setName("成功");
        return jobEntrySuccess;
    }

    /**
     * 创建工作关联转换节点
     * @param abstractRepository 资源库对象
     * @param directory 转换查找目录
     * @param name 转换名称
     * @return 转换节点
     */
    private static JobEntryTrans createJobEntryTrans(AbstractRepository abstractRepository, String directory, String name) {
        JobEntryTrans jobEntryTrans = new JobEntryTrans();
        // 指定从资源库中以转换名称的方式找到目标转换cgmTransName对象
        jobEntryTrans
                .setSpecificationMethod(ObjectLocationSpecificationMethod.getSpecificationMethodByCode("rep_name"));
        // 指定从哪个资源库查找转换对象
        jobEntryTrans.setRepository(abstractRepository);
        // 指定从资源库的哪个目录下查找转换对象
        jobEntryTrans.setDirectory(directory);
        // 指定被查找的转换目标名称
        jobEntryTrans.setTransname(name);
        return jobEntryTrans;
    }

    /**
     * 创建工作关联工作节点
     * @param abstractRepository 资源库对象
     * @param directory 转换查找目录
     * @param name 转换名称
     * @return 工作节点
     */
    private static JobEntryJob createJobEntryJob(AbstractRepository abstractRepository, String directory, String name) {
        JobEntryJob jobEntryJob = new JobEntryJob();
        // 指定从资源库中以转换名称的方式找到目标转换cgmTransName对象
        jobEntryJob
                .setSpecificationMethod(ObjectLocationSpecificationMethod.getSpecificationMethodByCode("rep_name"));
        // 指定从哪个资源库查找转换对象
        jobEntryJob.setRepository(abstractRepository);
        // 指定从资源库的哪个目录下查找转换对象
        jobEntryJob.setDirectory(directory);
        // 指定被查找的转换目标名称
        jobEntryJob.setJobName(name);
        jobEntryJob.setExecPerRow(true);
        return jobEntryJob;
    }
}
