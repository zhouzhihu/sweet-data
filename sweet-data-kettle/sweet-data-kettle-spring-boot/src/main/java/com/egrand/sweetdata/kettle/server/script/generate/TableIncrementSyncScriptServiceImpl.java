package com.egrand.sweetdata.kettle.server.script.generate;

import cn.hutool.core.util.StrUtil;
import com.egrand.sweetdata.core.enums.ModelTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptGenerationDTO;
import com.egrand.sweetdata.kettle.dto.ParameterDefinition;
import com.egrand.sweetdata.kettle.server.script.SyncScriptService;
import com.egrand.sweetdata.kettle.server.utils.RepositoryUtil;
import com.egrand.sweetdata.kettle.server.utils.ScriptUtils;
import org.pentaho.di.base.AbstractMeta;
import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.job.JobMeta;
import org.pentaho.di.repository.AbstractRepository;
import org.pentaho.di.repository.RepositoryDirectoryInterface;
import org.pentaho.di.trans.TransMeta;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TableIncrementSyncScriptServiceImpl implements SyncScriptService {

    @Override
    public AbstractMeta generate(AbstractRepository abstractRepository, RepositoryDirectoryInterface directory,
                                 DatabaseMeta sourceDatabaseMeta, DatabaseMeta targetDatabaseMeta, List<String> outputFieldList,
                                 String etlSql, DiScriptGenerationDTO diScriptGenerationDTO) throws Exception {
        // 目录路径
        String directoryPath = directory.getPath();
        // 公共目录路径
        String publicDirectoryPath = "/公共脚本";
        // 公共计算总页数转换流程名称
        String queryPageTransName = "build_page";
        // 公共设置值转换流程名称
        String setPageValueTransName = "set_page_value";
        // 循环执行工作流程名称
        String loopExecuteJobName = "loop_execute_" + diScriptGenerationDTO.getName();
        // 分页执行转换流程名称
        String executeByPageTransName = "execute_by_page_" + diScriptGenerationDTO.getName();
        // 设置运行参数
        List<ParameterDefinition> parameterDefinitionList = new ArrayList<>();
        parameterDefinitionList.add(new ParameterDefinition("PAGES", "", "总页数"));
        parameterDefinitionList.add(new ParameterDefinition("LIMIT", "", "每页记录数"));

        // 创建设置值转换流程
//        TransMeta setValuesTrans = ScriptUtils.createSetValuesTrans(setPageValueTransName);
//        setValuesTrans.setRepositoryDirectory(directory);
//        setValuesTrans.setName(setPageValueTransName);
//        abstractRepository.save(setValuesTrans, setPageValueTransName, null);
        // 创建分页执行转换流程
        TransMeta executeByPageTrans = ScriptUtils.createExecuteSyncByPageTrans(executeByPageTransName, sourceDatabaseMeta,
                targetDatabaseMeta, etlSql, diScriptGenerationDTO.getTargetTableSchema(),
                diScriptGenerationDTO.getTargetTableName(), 1000, outputFieldList);
        executeByPageTrans.setRepositoryDirectory(directory);
        executeByPageTrans.setName(executeByPageTransName);
        abstractRepository.save(executeByPageTrans, executeByPageTransName, null);
        // 创建计算分页转换流程
//        TransMeta queryPageTrans = ScriptUtils.creatQueryPageTrans(queryPageTransName, targetDatabaseMeta);
//        queryPageTrans.setRepositoryDirectory(directory);
//        queryPageTrans.setName(queryPageTransName);
//        abstractRepository.save(queryPageTrans, queryPageTransName, null);
        // 创建循环分页执行工作流程
        JobMeta loopExecuteJob = ScriptUtils.createLoopExecuteJob(abstractRepository, loopExecuteJobName, directoryPath,
                publicDirectoryPath, setPageValueTransName, executeByPageTransName);
        loopExecuteJob.setRepositoryDirectory(directory);
        loopExecuteJob.setName(loopExecuteJobName);
        abstractRepository.save(loopExecuteJob, loopExecuteJobName, null);

        return ScriptUtils.createPageExecuteMainJob(abstractRepository, diScriptGenerationDTO.getName(),
                directoryPath, publicDirectoryPath, queryPageTransName, loopExecuteJobName, parameterDefinitionList);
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
}
