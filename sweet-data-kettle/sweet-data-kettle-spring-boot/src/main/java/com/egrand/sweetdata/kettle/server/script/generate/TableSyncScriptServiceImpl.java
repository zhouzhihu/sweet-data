package com.egrand.sweetdata.kettle.server.script.generate;

import cn.hutool.core.util.StrUtil;
import com.egrand.sweetdata.core.enums.ModelTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptGenerationDTO;
import com.egrand.sweetdata.kettle.server.script.SyncScriptService;
import com.egrand.sweetdata.kettle.server.utils.JdbcUtils;
import org.pentaho.di.base.AbstractMeta;
import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.core.plugins.PluginRegistry;
import org.pentaho.di.core.plugins.StepPluginType;
import org.pentaho.di.repository.AbstractRepository;
import org.pentaho.di.trans.TransHopMeta;
import org.pentaho.di.trans.TransMeta;
import org.pentaho.di.trans.step.StepIOMetaInterface;
import org.pentaho.di.trans.step.StepMeta;
import org.pentaho.di.trans.steps.mergerows.MergeRowsMeta;
import org.pentaho.di.trans.steps.synchronizeaftermerge.SynchronizeAfterMergeMeta;
import org.pentaho.di.trans.steps.tableinput.TableInputMeta;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 表格同步脚本Service实现
 */
public class TableSyncScriptServiceImpl implements SyncScriptService {

    @Autowired
    private DataBaseProviderService dataBaseProviderService;

    @Override
    public AbstractMeta generate(AbstractRepository abstractRepository, DiScriptGenerationDTO diScriptGenerationDTO) throws Exception {
        List<String> matchFieldList = diScriptGenerationDTO.getMatchFieldList();
        List<String> fieldList = diScriptGenerationDTO.getFieldList();
        Map<String, DatasourceDTO> datasourceDTOMap = diScriptGenerationDTO.getDatasourceDTOList();
        String etlSql = diScriptGenerationDTO.getSourceEtlSql();

        //******************************************************************
        // 数据检查
        if (null == datasourceDTOMap || datasourceDTOMap.size() == 0
                || !datasourceDTOMap.containsKey("source") || !datasourceDTOMap.containsKey("target"))
            throw new SweetMessageException("源数据连接或目标数据连接不存在，不能生成脚本！");
        if (null == matchFieldList || matchFieldList.size() == 0)
            throw new SweetMessageException("匹配字段未设置，不能生成脚本！");
        if (null == fieldList || fieldList.size() == 0)
            throw new SweetMessageException("更新字段未配置，不能生成脚本！");
        if (StrUtil.isEmpty(etlSql))
            throw new SweetMessageException("源同步EtlSql为空，不能生成脚本");
        String targetSql = JdbcUtils.getTableQuerySql(datasourceDTOMap.get("target"), diScriptGenerationDTO.getTargetTableSchema(),
                diScriptGenerationDTO.getTargetTableName());
        if (StrUtil.isEmpty(targetSql))
            throw new SweetMessageException("目标同步Sql为空，不能生成脚本");
        //******************************************************************

        TransMeta transMeta = new TransMeta();
        // 设置转化的名称
        transMeta.setName(diScriptGenerationDTO.getName());
        // 添加转换的数据库连接
        for (DatasourceDTO datasourceDTO : datasourceDTOMap.values()) {
            transMeta.addDatabase(new DatabaseMeta(this.dataBaseProviderService.getDataBaseXml(datasourceDTO)));
        }
        // registry是给每个步骤生成一个标识Id用
        PluginRegistry registry = PluginRegistry.getInstance();

        //******************************************************************
        // 第一个表输入步骤(源表输入)
        TableInputMeta sourceTableInput = new TableInputMeta();
        String sourceTableInputPluginId = registry.getPluginId(StepPluginType.class, sourceTableInput);
        // 给表输入添加一个DatabaseMeta连接数据库
        DatabaseMeta sourceDatabaseSource = transMeta.findDatabase(diScriptGenerationDTO.getSourceDatabaseCode());
        sourceTableInput.setDatabaseMeta(sourceDatabaseSource);
        sourceTableInput.setSQL(etlSql);
        // 添加TableInputMeta到转换中
        StepMeta sourceTableInputMetaStep = new StepMeta(sourceTableInputPluginId, "源表输入", sourceTableInput);
        // 给步骤添加在spoon工具中的显示位置
        sourceTableInputMetaStep.setDraw(true);
        sourceTableInputMetaStep.setLocation(160, 128);
        transMeta.addStep(sourceTableInputMetaStep);
        //******************************************************************

        //*****************************************************************
        // 第二个表输入步骤(目标表输入)
        TableInputMeta targetTableInput = new TableInputMeta();
        String targetTableInputPluginId = registry.getPluginId(StepPluginType.class, targetTableInput);
        // 给表输入添加一个DatabaseMeta连接数据库
        DatabaseMeta targetDatabaseSource = transMeta.findDatabase(diScriptGenerationDTO.getTargetDatabaseCode());
        targetTableInput.setDatabaseMeta(targetDatabaseSource);
        targetTableInput.setSQL(targetSql);
        // 添加TableInputMeta到转换中
        StepMeta targetTableInputMetaStep = new StepMeta(targetTableInputPluginId, "目标表输入", targetTableInput);
        // 给步骤添加在spoon工具中的显示位置
        targetTableInputMetaStep.setDraw(true);
        targetTableInputMetaStep.setLocation(160, 240);
        transMeta.addStep(targetTableInputMetaStep);
        //******************************************************************

        //******************************************************************
        // 第三个步骤合并记录
        MergeRowsMeta mergeRows = new MergeRowsMeta();
        String mergeRowsPluginId = registry.getPluginId(StepPluginType.class, mergeRows);
        StepIOMetaInterface stepIOMeta = mergeRows.getStepIOMeta();
        stepIOMeta.getInfoStreams().get(0).setStepMeta(targetTableInputMetaStep);
        stepIOMeta.getInfoStreams().get(1).setStepMeta(sourceTableInputMetaStep);
        mergeRows.setFlagField("flagfield");
        mergeRows.setKeyFields(matchFieldList.toArray(new String[matchFieldList.size()]));
        mergeRows.setValueFields(fieldList.toArray(new String[fieldList.size()]));
        // 添加MergeRowsMeta到转换中
        StepMeta mergeRowsMetaStep = new StepMeta(mergeRowsPluginId, "合并记录", mergeRows);
        transMeta.addStep(mergeRowsMetaStep);
        // 给步骤添加在spoon工具中的显示位置
        targetTableInputMetaStep.setDraw(true);
        targetTableInputMetaStep.setLocation(368, 208);
        transMeta.addStep(targetTableInputMetaStep);
        //******************************************************************

        //******************************************************************
        //添加HOP把两个输入和合并的步骤关联
        transMeta.addTransHop(new TransHopMeta(sourceTableInputMetaStep, mergeRowsMetaStep));
        transMeta.addTransHop(new TransHopMeta(targetTableInputMetaStep, mergeRowsMetaStep));
        //******************************************************************

        //******************************************************************
        //第四个步骤同步数据
        SynchronizeAfterMergeMeta synchronizeAfterMerge = new SynchronizeAfterMergeMeta();
        String synchronizeAfterPluginId = registry.getPluginId(StepPluginType.class, synchronizeAfterMerge);
        synchronizeAfterMerge.setCommitSize(10000); //设置事务提交数量
        // 给表输入添加一个DatabaseMeta连接数据库
        DatabaseMeta synchronizeDatabaseSource = transMeta.findDatabase(diScriptGenerationDTO.getTargetDatabaseCode());
        synchronizeAfterMerge.setDatabaseMeta(synchronizeDatabaseSource);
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
        synchronizeAfterMetaStep.setLocation(528, 208);
        transMeta.addStep(synchronizeAfterMetaStep);
        //******************************************************************

        //******************************************************************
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
        return "full".equalsIgnoreCase(updateMethod) && (ModelTypeEnum.TABLE.getCode().equalsIgnoreCase(type)
                || ModelTypeEnum.SQL.getCode().equalsIgnoreCase(type)) && !splitPage;
    }
}
