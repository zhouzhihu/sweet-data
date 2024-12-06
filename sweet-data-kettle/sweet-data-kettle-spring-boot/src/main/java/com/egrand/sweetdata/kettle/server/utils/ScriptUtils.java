package com.egrand.sweetdata.kettle.server.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.egrand.sweetdata.core.provider.script.FieldValidation;
import com.egrand.sweetdata.core.provider.script.ParameterDefinition;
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
import org.pentaho.di.trans.steps.getvariable.GetVariableMeta;
import org.pentaho.di.trans.steps.rowsfromresult.RowsFromResultMeta;
import org.pentaho.di.trans.steps.rowstoresult.RowsToResultMeta;
import org.pentaho.di.trans.steps.setvariable.SetVariableMeta;
import org.pentaho.di.trans.steps.tableinput.TableInputMeta;
import org.pentaho.di.trans.steps.tableoutput.TableOutputMeta;
import org.pentaho.di.trans.steps.validator.Validation;
import org.pentaho.di.trans.steps.validator.ValidatorMeta;

import java.util.ArrayList;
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
     * 创建计算分页转换流程
     * @param name 名称
     * @param etlSql 同步SQL
     * @param sourceDatabaseMeta 源数据库
     * @return 计算分页转换流程
     */
    public static TransMeta creatQueryTotalTrans(String name, String etlSql, DatabaseMeta sourceDatabaseMeta) {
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
        totalTableInput.setSQL("select count(1) as total from (" + etlSql + ") tmp;");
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
                                               String directoryPath, String setPageValueTransDirectoryPath, String setPageValueTransName,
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
        JobEntryCopy setValues = new JobEntryCopy(createJobEntryTrans(abstractRepository, setPageValueTransDirectoryPath, setPageValueTransName));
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
        rowsFromResult.setFieldname(new String[] { "page" });
        rowsFromResult.setType(new int[]{ 5 });
        rowsFromResult.setPrecision(new int[] { 0 });
        rowsFromResult.setLength(new int[] { 10 });
        // 添加RowsFromResultMeta到转换中
        StepMeta rowsFromResultStepMeta = new StepMeta("获取分页字段值", rowsFromResult);
        // 给步骤添加在spoon工具中的显示位置
        rowsFromResultStepMeta.setDraw(true);
        rowsFromResultStepMeta.setLocation(224, 272);
        transMeta.addStep(rowsFromResultStepMeta);
        //******************************************************************

        //******************************************************************
        // 第二个设置分页字段变量步骤
        SetVariableMeta setVariable = new SetVariableMeta();
        setVariable.setFieldName(new String[] { "page" });
        setVariable.setVariableName(new String[] { "PAGE" });
        setVariable.setVariableType(new int[] { 3 });
        setVariable.setDefaultValue(new String[] { "0" });
        // 添加SetVariableMeta到转换中
        StepMeta setVariableStepMeta = new StepMeta("设置分页字段变量", setVariable);
        // 给步骤添加在spoon工具中的显示位置
        setVariableStepMeta.setDraw(true);
        setVariableStepMeta.setLocation(424, 272);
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
