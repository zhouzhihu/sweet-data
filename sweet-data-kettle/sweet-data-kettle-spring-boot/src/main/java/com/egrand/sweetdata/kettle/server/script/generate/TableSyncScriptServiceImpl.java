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
import org.pentaho.di.trans.steps.mergerows.MergeRowsMeta;
import org.pentaho.di.trans.steps.selectvalues.SelectMetadataChange;
import org.pentaho.di.trans.steps.selectvalues.SelectValuesMeta;
import org.pentaho.di.trans.steps.sort.SortRowsMeta;
import org.pentaho.di.trans.steps.synchronizeaftermerge.SynchronizeAfterMergeMeta;
import org.pentaho.di.trans.steps.tableinput.TableInputMeta;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 表格同步脚本Service实现
 */
public class TableSyncScriptServiceImpl implements SyncScriptService {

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
        transMeta.addDatabase(sourceDatabaseMeta);
        transMeta.addDatabase(targetDatabaseMeta);
        // registry是给每个步骤生成一个标识Id用
        PluginRegistry registry = PluginRegistry.getInstance();

        //******************************************************************
        // 第一个表输入步骤(源表输入)
        TableInputMeta sourceTableInput = new TableInputMeta();
        String sourceTableInputPluginId = registry.getPluginId(StepPluginType.class, sourceTableInput);
        // 给表输入添加一个DatabaseMeta连接数据库
        sourceTableInput.setDatabaseMeta(sourceDatabaseMeta);
        sourceTableInput.setSQL(diScriptGenerationDTO.getSourceEtlSql());
        // 添加TableInputMeta到转换中
        StepMeta sourceTableInputMetaStep = new StepMeta(sourceTableInputPluginId, "源表输入", sourceTableInput);
        // 给步骤添加在spoon工具中的显示位置
        sourceTableInputMetaStep.setDraw(true);
        sourceTableInputMetaStep.setLocation(208, 144);
        transMeta.addStep(sourceTableInputMetaStep);
        //******************************************************************

        //******************************************************************
        // 第二个源字段格式化步骤
        SelectValuesMeta sourceSelectValues = new SelectValuesMeta();
        // 构建SelectMetadataChange数组
        List<SelectMetadataChange> selectMetadataChanges = new ArrayList<>();
        for (int i = 0; i < fieldList.size(); i++) {
            SelectMetadataChange change = new SelectMetadataChange(sourceSelectValues);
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
        sourceSelectValues.setMeta(selectMetadataChanges.toArray(new SelectMetadataChange[0]));
        String sourceSelectValuesPluginId = registry.getPluginId(StepPluginType.class, sourceSelectValues);
        // 添加SelectValuesMeta到转换中
        StepMeta sourceSelectValuesMetaStep = new StepMeta(sourceSelectValuesPluginId, "源字段格式化", sourceSelectValues);
        // 给步骤添加在spoon工具中的显示位置
        sourceSelectValuesMetaStep.setDraw(true);
        sourceSelectValuesMetaStep.setLocation(320, 144);
        transMeta.addStep(sourceSelectValuesMetaStep);
        //*****************************************************************

        //******************************************************************
        // 第三个源数据排序记录步骤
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
        sortRowsMetaStep.setLocation(416, 144);
        transMeta.addStep(sortRowsMetaStep);
        //*****************************************************************

        //*****************************************************************
        // 第四个表输入步骤(目标表输入)
        TableInputMeta targetTableInput = new TableInputMeta();
        String targetTableInputPluginId = registry.getPluginId(StepPluginType.class, targetTableInput);
        // 给表输入添加一个DatabaseMeta连接数据库
        targetTableInput.setDatabaseMeta(targetDatabaseMeta);
        targetTableInput.setSQL(targetSql);
        // 添加TableInputMeta到转换中
        StepMeta targetTableInputMetaStep = new StepMeta(targetTableInputPluginId, "目标表输入", targetTableInput);
        // 给步骤添加在spoon工具中的显示位置
        targetTableInputMetaStep.setDraw(true);
        targetTableInputMetaStep.setLocation(208, 288);
        transMeta.addStep(targetTableInputMetaStep);
        //******************************************************************

        //*****************************************************************
        // 第五个目标字段格式化步骤
        SelectValuesMeta targetSelectValues = new SelectValuesMeta();
        // 构建SelectMetadataChange数组
        List<SelectMetadataChange> targetSelectMetadataChanges = new ArrayList<>();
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
            targetSelectMetadataChanges.add(change);
        }
        targetSelectValues.setMeta(targetSelectMetadataChanges.toArray(new SelectMetadataChange[0]));
        String targetSelectValuesPluginId = registry.getPluginId(StepPluginType.class, targetSelectValues);
        // 添加SelectValuesMeta到转换中
        StepMeta targetSelectValuesMetaStep = new StepMeta(targetSelectValuesPluginId, "目标字段格式化", targetSelectValues);
        // 给步骤添加在spoon工具中的显示位置
        targetSelectValuesMetaStep.setDraw(true);
        targetSelectValuesMetaStep.setLocation(320, 288);
        transMeta.addStep(targetSelectValuesMetaStep);
        //******************************************************************

        //*****************************************************************
        // 第五个目标数据排序记录步骤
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
        StepMeta targetSortRowsMetaStep = new StepMeta(targetSortRowsPluginId, "目标数据排序记录", targetSortRows);
        // 给步骤添加在spoon工具中的显示位置
        targetSortRowsMetaStep.setDraw(true);
        targetSortRowsMetaStep.setLocation(416, 288);
        transMeta.addStep(targetSortRowsMetaStep);
        //******************************************************************

        //******************************************************************
        // 第三个步骤合并记录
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
        mergeRowsMetaStep.setLocation(576, 224);
        transMeta.addStep(mergeRowsMetaStep);
        //******************************************************************

        //******************************************************************
        //第四个步骤同步数据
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
        synchronizeAfterMetaStep.setLocation(704, 224);
        transMeta.addStep(synchronizeAfterMetaStep);
        //******************************************************************

        //******************************************************************
        //添加HOP把两个输入和合并的步骤关联
        transMeta.addTransHop(new TransHopMeta(sourceTableInputMetaStep, sourceSelectValuesMetaStep));
        transMeta.addTransHop(new TransHopMeta(sourceSelectValuesMetaStep, sortRowsMetaStep));

        transMeta.addTransHop(new TransHopMeta(targetTableInputMetaStep, targetSelectValuesMetaStep));
        transMeta.addTransHop(new TransHopMeta(targetSelectValuesMetaStep, targetSortRowsMetaStep));

        transMeta.addTransHop(new TransHopMeta(sortRowsMetaStep, mergeRowsMetaStep));
        transMeta.addTransHop(new TransHopMeta(targetSortRowsMetaStep, mergeRowsMetaStep));
        //添加HOP把合并和数据同步的步骤关联
        transMeta.addTransHop(new TransHopMeta(mergeRowsMetaStep, synchronizeAfterMetaStep));
        //******************************************************************
        return transMeta;
    }

    /**
     * SQL模型和Table模型支持，支持同步增量、同步修改和同步删除数据的全量不分页更新
     * @param type 类型
     * @param updateMethod 更新方式(全量更新:full;增量更新:increment)
     * @param syncIncrementData 是否同步增量数据
     * @param syncModifyData 是否同步修改数据
     * @param syncDeleteData 是否同步删除数据
     * @param splitPage 是否分页
     * @return
     */
    @Override
    public Boolean isMatch(String type, String updateMethod, Boolean syncIncrementData, Boolean syncModifyData, Boolean syncDeleteData, Boolean splitPage) {
        return (ModelTypeEnum.TABLE.getCode().equalsIgnoreCase(type) || ModelTypeEnum.SQL.getCode().equalsIgnoreCase(type)) && !splitPage;
    }

    @Override
    public JSONObject getScriptExtendedSetting() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.putOnce(DiScriptVO.SOURCE_OUTPUT_STEP_NAME, "新记录数据排序");
        jsonObject.putOnce(DiScriptVO.TARGET_OUTPUT_STEP_NAME, "目标数据排序记录");
        jsonObject.putOnce(DiScriptVO.INPUT_STEP_NAME, "数据同步");
        return jsonObject;
    }
}
