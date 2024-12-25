package com.egrand.sweetdata.kettle.server.script.generate;

import cn.hutool.json.JSONObject;
import com.egrand.sweetdata.core.enums.ModelTypeEnum;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptGenerationDTO;
import com.egrand.sweetdata.core.provider.script.vo.DiScriptVO;
import com.egrand.sweetdata.kettle.server.script.SyncScriptService;
import com.egrand.sweetdata.kettle.server.utils.ScriptUtils;
import org.pentaho.di.base.AbstractMeta;
import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.job.JobMeta;
import org.pentaho.di.repository.AbstractRepository;
import org.pentaho.di.repository.RepositoryDirectoryInterface;
import org.pentaho.di.trans.TransMeta;

public class TableIncrementSyncScriptServiceImpl implements SyncScriptService {

    private String executeByPageTransName = "";

    @Override
    public AbstractMeta generate(AbstractRepository abstractRepository, RepositoryDirectoryInterface directory, DatabaseMeta platformDatabaseMeta,
                                 DatabaseMeta sourceDatabaseMeta,
                                 DatabaseMeta targetDatabaseMeta, DiScriptGenerationDTO diScriptGenerationDTO) throws Exception {
        // 目录路径
        String directoryPath = directory.getPath();
        // 公共设置值转换流程名称
        String setPageValueTransName = diScriptGenerationDTO.getName() + "_set_page_value";
        // 计算分页数转换流程名称
        String queryTotalTransName = diScriptGenerationDTO.getName() + "_build_total";
        // 计算分页数转换流程名称
        String queryPageTransName = diScriptGenerationDTO.getName() + "_build_page";
        // 循环执行工作流程名称
        String loopExecuteJobName = diScriptGenerationDTO.getName() + "_loop_execute";
        // 分页执行转换流程名称
        this.executeByPageTransName = diScriptGenerationDTO.getName() + "_execute_by_page";
        // 创建计算总数转换流程
        TransMeta queryTotalTrans = ScriptUtils.creatQueryTotalTrans(queryTotalTransName, diScriptGenerationDTO.getSourceEtlTotalSql(), sourceDatabaseMeta);
        queryTotalTrans.setRepositoryDirectory(directory);
        queryTotalTrans.setName(queryTotalTransName);
        abstractRepository.save(queryTotalTrans, queryTotalTransName, null);
        // 创建计算分页转换流程
        TransMeta queryPageTrans = ScriptUtils.creatQueryPageTrans(queryPageTransName, platformDatabaseMeta);
        queryPageTrans.setRepositoryDirectory(directory);
        queryPageTrans.setName(queryPageTransName);
        abstractRepository.save(queryPageTrans, queryPageTransName, null);
        // 创建设置值转换流程
        TransMeta setValuesTrans = ScriptUtils.createSetValuesTrans(setPageValueTransName);
        setValuesTrans.setRepositoryDirectory(directory);
        setValuesTrans.setName(setPageValueTransName);
        abstractRepository.save(setValuesTrans, setPageValueTransName, null);
        // 创建分页执行转换流程
        TransMeta executeByPageTrans = ScriptUtils.createExecuteSyncByPageTrans(this.executeByPageTransName, sourceDatabaseMeta,
                targetDatabaseMeta, diScriptGenerationDTO.getSourceEtlPageSql(), diScriptGenerationDTO.getTargetTableSchema(),
                diScriptGenerationDTO.getTargetTableName(), 1000, diScriptGenerationDTO.getFieldList());
        executeByPageTrans.setRepositoryDirectory(directory);
        executeByPageTrans.setName(this.executeByPageTransName);
        abstractRepository.save(executeByPageTrans, this.executeByPageTransName, null);
        // 创建循环分页执行工作流程
        JobMeta loopExecuteJob = ScriptUtils.createLoopExecuteJob(abstractRepository, loopExecuteJobName, directoryPath,
                setPageValueTransName, this.executeByPageTransName);
        loopExecuteJob.setRepositoryDirectory(directory);
        loopExecuteJob.setName(loopExecuteJobName);
        abstractRepository.save(loopExecuteJob, loopExecuteJobName, null);

        return ScriptUtils.createPageExecuteMainJob(abstractRepository, diScriptGenerationDTO.getName(),
                directoryPath, queryTotalTransName, queryPageTransName, loopExecuteJobName, diScriptGenerationDTO.getParameterDefinitionList());
    }

    /**
     * SQL模型和Table模型支持，只支持同步增量的分页增量更新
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
        return "increment".equalsIgnoreCase(updateMethod) && (ModelTypeEnum.TABLE.getCode().equalsIgnoreCase(type)
                || ModelTypeEnum.SQL.getCode().equalsIgnoreCase(type)) && (syncIncrementData && !syncModifyData && !syncDeleteData) && splitPage;
    }

    @Override
    public JSONObject getScriptExtendedSetting() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.putOnce(DiScriptVO.PRIMARY_TRANS_NAME, this.executeByPageTransName);
        jsonObject.putOnce(DiScriptVO.SOURCE_OUTPUT_STEP_NAME, "源表输入");
        jsonObject.putOnce(DiScriptVO.INPUT_STEP_NAME, "目标表输出");
        return jsonObject;
    }
}
