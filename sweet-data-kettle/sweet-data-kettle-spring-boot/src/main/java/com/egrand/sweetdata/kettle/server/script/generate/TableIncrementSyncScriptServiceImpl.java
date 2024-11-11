package com.egrand.sweetdata.kettle.server.script.generate;

import cn.hutool.core.util.StrUtil;
import com.egrand.sweetdata.core.enums.ModelTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptGenerationDTO;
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

import java.util.List;
import java.util.Map;

public class TableIncrementSyncScriptServiceImpl implements SyncScriptService {

    @Autowired
    private DataBaseProviderService dataBaseProviderService;

    @Override
    public AbstractMeta generate(AbstractRepository abstractRepository, DiScriptGenerationDTO diScriptGenerationDTO) throws Exception {
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree()
                .findDirectory(RepositoryUtil.getObjectId(abstractRepository, diScriptGenerationDTO.getDirId()));
        List<String> fieldList = diScriptGenerationDTO.getFieldList();
        Map<String, DatasourceDTO> datasourceDTOMap = diScriptGenerationDTO.getDatasourceDTOList();
        String etlSql = diScriptGenerationDTO.getSourceEtlSql();
        // 数据检查
        if (null == datasourceDTOMap || datasourceDTOMap.size() == 0
                || !datasourceDTOMap.containsKey("source") || !datasourceDTOMap.containsKey("target"))
            throw new SweetMessageException("源数据连接或目标数据连接不存在，不能生成脚本！");
        if (null == fieldList || fieldList.size() == 0)
            throw new SweetMessageException("更新字段未配置，不能生成脚本！");
        if (StrUtil.isEmpty(etlSql))
            throw new SweetMessageException("源同步EtlSql为空，不能生成脚本");
        DatabaseMeta sourceDatabaseMeta = new DatabaseMeta(this.dataBaseProviderService.getDataBaseXml(datasourceDTOMap.get("source")));
        DatabaseMeta targetDatabaseMeta = new DatabaseMeta(this.dataBaseProviderService.getDataBaseXml(datasourceDTOMap.get("target")));
        // 目录路径
        String directoryPath = directory.getPath();
        // 计算总页数转换流程名称
        String queryPageTransName = "build_query_page";
        // 循环执行工作流程名称
        String loopExecuteJobName = "loop_execute";
        // 设置值转换流程名称
        String setValuesTransName = "set_values";
        // 分页执行转换流程名称
        String executeByPageTransName = "execute_by_page";

        // 创建设置值转换流程
        TransMeta setValuesTrans = ScriptUtils.createSetValuesTrans(setValuesTransName);
        setValuesTrans.setRepositoryDirectory(directory);
        setValuesTrans.setName(setValuesTransName);
        abstractRepository.save(setValuesTrans, setValuesTransName, null);
        // 创建分页执行转换流程
        TransMeta executeByPageTrans = ScriptUtils.createExecuteByPageTrans(executeByPageTransName, sourceDatabaseMeta,
                targetDatabaseMeta, etlSql, diScriptGenerationDTO.getTargetTableSchema(),
                diScriptGenerationDTO.getTargetTableName(), 1000, fieldList);
        executeByPageTrans.setRepositoryDirectory(directory);
        executeByPageTrans.setName(executeByPageTransName);
        abstractRepository.save(executeByPageTrans, executeByPageTransName, null);
        // 创建计算分页转换流程
        TransMeta queryPageTrans = ScriptUtils.creatQueryPageTrans(queryPageTransName, targetDatabaseMeta);
        queryPageTrans.setRepositoryDirectory(directory);
        queryPageTrans.setName(queryPageTransName);
        abstractRepository.save(queryPageTrans, queryPageTransName, null);
        // 创建循环分页执行工作流程
        JobMeta loopExecuteJob = ScriptUtils.createLoopExecuteJob(abstractRepository, loopExecuteJobName, directoryPath, setValuesTransName, executeByPageTransName);
        loopExecuteJob.setRepositoryDirectory(directory);
        loopExecuteJob.setName(loopExecuteJobName);
        abstractRepository.save(loopExecuteJob, loopExecuteJobName, null);

        return ScriptUtils.createIncrementSyncMainJob(abstractRepository, diScriptGenerationDTO.getName(), directoryPath, queryPageTransName, loopExecuteJobName);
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
