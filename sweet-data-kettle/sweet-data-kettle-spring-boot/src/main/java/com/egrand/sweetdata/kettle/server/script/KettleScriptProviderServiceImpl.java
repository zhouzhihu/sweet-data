package com.egrand.sweetdata.kettle.server.script;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.egrand.sweetdata.core.enums.ModelTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.interceptor.TreeDTO;
import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
import com.egrand.sweetdata.core.provider.script.FieldValidation;
import com.egrand.sweetdata.core.provider.script.ScriptProviderService;
import com.egrand.sweetdata.core.provider.script.dto.*;
import com.egrand.sweetdata.core.provider.script.vo.DiScriptVO;
import com.egrand.sweetdata.core.utils.DiCanstant;
import com.egrand.sweetdata.core.utils.FileUtil;
import com.egrand.sweetdata.kettle.server.utils.RepositoryUtil;
import com.egrand.sweetdata.kettle.server.utils.ScriptUtils;
import org.pentaho.di.base.AbstractMeta;
import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.core.exception.KettleXMLException;
import org.pentaho.di.core.plugins.PluginRegistry;
import org.pentaho.di.core.plugins.StepPluginType;
import org.pentaho.di.job.JobMeta;
import org.pentaho.di.repository.*;
import org.pentaho.di.repository.filerep.KettleFileRepository;
import org.pentaho.di.repository.kdr.KettleDatabaseRepository;
import org.pentaho.di.trans.TransHopMeta;
import org.pentaho.di.trans.TransMeta;
import org.pentaho.di.trans.step.StepMeta;
import org.pentaho.di.trans.steps.insertupdate.InsertUpdateMeta;
import org.pentaho.di.trans.steps.tableinput.TableInputMeta;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Kettle提供的脚本接口Service实现
 */
public class KettleScriptProviderServiceImpl implements ScriptProviderService {

    @Autowired
    private SyncScriptServiceFactory syncScriptServiceFactory;

    @Autowired
    private DataBaseProviderService dataBaseProviderService;

    @Override
    public String add(DiScriptSaveDTO diScriptSaveDTO) throws Exception {
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(diScriptSaveDTO.getRepId());
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree()
                .findDirectory(RepositoryUtil.getObjectId(abstractRepository, diScriptSaveDTO.getDirId()));
        ObjectId id;
        if (DiCanstant.TRANS.equals(diScriptSaveDTO.getType())) {
            id = abstractRepository.getTransformationID(diScriptSaveDTO.getName(), directory);
            if (null != id)
                throw new SweetMessageException("当前转换已存在！");
            TransMeta a = new TransMeta();
            a.setRepositoryDirectory(directory);
            a.setName(diScriptSaveDTO.getName());
            abstractRepository.save(a, diScriptSaveDTO.getName(), null);
            id = abstractRepository.getTransformationID(diScriptSaveDTO.getName(), directory);
        } else {
            id = abstractRepository.getJobId(diScriptSaveDTO.getName(), directory);
            if (null != id)
                throw new SweetMessageException("当前作业已存在！");
            JobMeta jobMeta = new JobMeta();
            jobMeta.setRepositoryDirectory(directory);
            jobMeta.setName(diScriptSaveDTO.getName());
            abstractRepository.save(jobMeta, diScriptSaveDTO.getName(), null);
            id = abstractRepository.getJobId(diScriptSaveDTO.getName(), directory);
        }
        return id.getId();
    }

    @Override
    public void update(DiScriptUpdateDTO diScriptUpdateDTO) throws Exception {
        // 获取抽象仓库
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(diScriptUpdateDTO.getRepId());
        // 加载仓库目录树并找到目标目录
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().
                findDirectory(RepositoryUtil.getObjectId(abstractRepository, diScriptUpdateDTO.getDirId()));
        // 根据脚本类型进行重命名操作
        if (DiCanstant.TRANS.equals(diScriptUpdateDTO.getType())) {
            // 若脚本类型为转换，则重命名转换
            abstractRepository.renameTransformation(new LongObjectId(Long.valueOf(diScriptUpdateDTO.getScriptId())),
                    directory, diScriptUpdateDTO.getName());
        } else {
            // 若脚本类型为作业，则重命名作业
            abstractRepository.renameJob(new LongObjectId(Long.valueOf(diScriptUpdateDTO.getScriptId())),
                    directory, diScriptUpdateDTO.getName());
        }
    }

    @Override
    public Boolean move(DiScriptMoveDTO diScriptMoveDTO) throws Exception {
        AtomicReference<Boolean> isMove = new AtomicReference<>(true);
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(diScriptMoveDTO.getRepId());
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().
                findDirectory(RepositoryUtil.getObjectId(abstractRepository, diScriptMoveDTO.getDirId()));
        LongObjectId scriptId = new LongObjectId(Long.valueOf(diScriptMoveDTO.getScriptId()));
        //判断目标目录是否有重名
        List<RepositoryElementMetaInterface> jobAndTransformationObjects = abstractRepository.
                getJobAndTransformationObjects(directory.getObjectId(), false);
        if (DiCanstant.TRANS.equals(diScriptMoveDTO.getType())) {
            TransMeta transMeta = abstractRepository.loadTransformation(scriptId, null);
            jobAndTransformationObjects.forEach(meta -> {
                if (meta.getName().equals(transMeta.getName())) {
                    isMove.set(false);
                }
            });
            if (isMove.get()) {
                abstractRepository.renameTransformation(scriptId, directory, null);
                return true;
            }
            return false;
        } else {
            JobMeta jobMeta = abstractRepository.loadJob(scriptId, null);
            jobAndTransformationObjects.forEach(meta -> {
                if (meta.getName().equals(jobMeta.getName())) {
                    isMove.set(false);
                }
            });
            if (isMove.get()) {
                abstractRepository.renameJob(new LongObjectId(Long.valueOf(diScriptMoveDTO.getScriptId())), directory, null);
                return true;
            }
            return false;
        }
    }

    @Override
    public void delete(String repId, String id, String type) throws Exception {
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(repId);
        if (DiCanstant.TRANS.equals(type)) {
            if(abstractRepository instanceof KettleFileRepository)
                abstractRepository.deleteTransformation(new StringObjectId(id));
            if (abstractRepository instanceof KettleDatabaseRepository)
                abstractRepository.deleteTransformation(new LongObjectId(Long.valueOf(id)));
        } else {
            if(abstractRepository instanceof KettleFileRepository)
                abstractRepository.deleteJob(new StringObjectId(id));
            if (abstractRepository instanceof KettleDatabaseRepository)
                abstractRepository.deleteJob(new LongObjectId(Long.valueOf(id)));
        }
    }

    @Override
    public List<TreeDTO<String>> findDiScriptByCategoryId(String repId, String categoryId) {
        List<TreeDTO<String>> subdirectories = null;
        try {
            AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(repId);
            RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree().
                    findDirectory(RepositoryUtil.getObjectId(abstractRepository, categoryId));
            subdirectories = RepositoryUtil.getElementTree(abstractRepository, directory, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return subdirectories;
    }

    @Override
    public DiScriptVO generation(DiScriptGenerationDTO diScriptGenerationDTO) throws Exception {
        //******************************************************************
        // 检查数据库配置
        Map<String, DatasourceDTO> datasourceDTOMap = diScriptGenerationDTO.getDatasourceDTOList();
        if (null == datasourceDTOMap || datasourceDTOMap.isEmpty())
            throw new SweetMessageException("数据库配置为空，不能生成脚本！");
        DatabaseMeta sourceDatabaseMeta = null;
        if (!ModelTypeEnum.INTERFACE.getCode().equalsIgnoreCase(diScriptGenerationDTO.getModelType())) {
            if (!datasourceDTOMap.containsKey("source"))
                throw new SweetMessageException("源数据连接不存在，不能生成脚本！");
            sourceDatabaseMeta = new DatabaseMeta(this.dataBaseProviderService.getDataBaseXml(datasourceDTOMap.get("source")));
        }
        if (!datasourceDTOMap.containsKey("target"))
            throw new SweetMessageException("目标数据连接不存在，不能生成脚本！");
        DatabaseMeta targetDatabaseMeta = new DatabaseMeta(this.dataBaseProviderService.getDataBaseXml(datasourceDTOMap.get("target")));
        DatabaseMeta platformDatabaseMeta = new DatabaseMeta(this.dataBaseProviderService.getDataBaseXml(datasourceDTOMap.get("platform")));
        // 检查输出字段配置
        List<String> outputFieldList = diScriptGenerationDTO.getFieldList();
        if (null == outputFieldList || outputFieldList.size() == 0)
            throw new SweetMessageException("输出字段未配置，不能生成脚本！");
        // 检查EtlSQL配置
        if (!ModelTypeEnum.INTERFACE.getCode().equalsIgnoreCase(diScriptGenerationDTO.getModelType())) {
            String etlSql = diScriptGenerationDTO.getSourceEtlSql();
            if (StrUtil.isEmpty(etlSql))
                throw new SweetMessageException("源同步EtlSql为空，不能生成脚本");
        }
        //******************************************************************

        //******************************************************************
        // 根据要求，获取转换服务Service
        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(diScriptGenerationDTO.getRepId());
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree()
                .findDirectory(RepositoryUtil.getObjectId(abstractRepository, diScriptGenerationDTO.getDirId()));
        SyncScriptService syncScriptService = syncScriptServiceFactory.getSyncScriptService(diScriptGenerationDTO);
        if (null == syncScriptService)
            throw new SweetMessageException("转换脚本实现不存在，转换错误！");
        //******************************************************************

        //******************************************************************
        // 调用服务Service，生成kettle工作/转换，保存到资源库，并返回相关信息
        AbstractMeta a = syncScriptService.generate(abstractRepository, directory, platformDatabaseMeta,
                sourceDatabaseMeta, targetDatabaseMeta, diScriptGenerationDTO);
        a.setRepositoryDirectory(directory);
        a.setName(diScriptGenerationDTO.getName());
        abstractRepository.save(a, diScriptGenerationDTO.getName(), null);
        DiScriptVO diScriptVO = new DiScriptVO();
        ObjectId id;
        if (a instanceof TransMeta) {
            diScriptVO.setScriptType("1");
            id = abstractRepository.getTransformationID(diScriptGenerationDTO.getName(), directory);
        } else {
            id = abstractRepository.getJobId(diScriptGenerationDTO.getName(), directory);
            diScriptVO.setScriptType("0");
        }
        diScriptVO.setScriptId(id.getId());
        diScriptVO.setScriptName(a.getName());
        String rdiPath = a.getRepositoryDirectory().getPath();
        if (rdiPath.endsWith(FileUtil.separator)) {
            diScriptVO.setScriptPath(rdiPath.concat(a.getName()));
        } else {
            diScriptVO.setScriptPath(rdiPath.concat(FileUtil.separator).concat(a.getName()));
        }
        diScriptVO.setScriptExtendedSetting(syncScriptService.getScriptExtendedSetting());
        return diScriptVO;
    }

    @Override
    public DiScriptVO generationValidate(DiScriptValidatorDTO diScriptValidatorDTO) throws Exception {
        //******************************************************************
        // 检查数据库配置
        Map<String, DatasourceDTO> datasourceDTOMap = diScriptValidatorDTO.getDatasourceDTOList();
        if (null == datasourceDTOMap || datasourceDTOMap.size() == 0
                || !datasourceDTOMap.containsKey("validate") || !datasourceDTOMap.containsKey("validateSuccess")
                || !datasourceDTOMap.containsKey("validateFailed"))
            throw new SweetMessageException("校验源数据连接、校验成功数据连接和校验失败数据连接不存在，不能生成校验脚本！");
        DatabaseMeta validateDatabaseMeta = new DatabaseMeta(this.dataBaseProviderService.getDataBaseXml(datasourceDTOMap.get("validate")));
        DatabaseMeta platformDatabaseMeta = new DatabaseMeta(this.dataBaseProviderService.getDataBaseXml(datasourceDTOMap.get("platform")));
        DatabaseMeta validateSuccessDatabaseMeta = new DatabaseMeta(this.dataBaseProviderService.getDataBaseXml(datasourceDTOMap.get("validateSuccess")));
        DatabaseMeta validateFailedDatabaseMeta = new DatabaseMeta(this.dataBaseProviderService.getDataBaseXml(datasourceDTOMap.get("validateFailed")));
        // 检查是否存在SQL
        String sql = diScriptValidatorDTO.getSql();
        if (StrUtil.isEmpty(sql)) {
            throw new SweetMessageException("获取校验表SQL为空，不能生成校验脚本！");
        }
        String pageSql = diScriptValidatorDTO.getPageSql();
        if (StrUtil.isEmpty(pageSql)) {
            throw new SweetMessageException("获取校验表分页SQL为空，不能生成校验脚本！");
        }
        String totalSql = diScriptValidatorDTO.getTotalSql();
        if (StrUtil.isEmpty(totalSql)) {
            throw new SweetMessageException("获取校验表计算总量SQL为空，不能生成校验脚本！");
        }
        // 检查是否存在校验字段
        List<FieldValidation> fieldValidationList = diScriptValidatorDTO.getFieldValidationList();
        if (null == fieldValidationList || fieldValidationList.size() == 0) {
            throw new SweetMessageException("需要校验的字段未指定规则，不能生成校验脚本！");
        }
        // 检查字段配置
        List<String> fieldList = diScriptValidatorDTO.getFieldList();
        if (null == fieldList || fieldList.size() == 0)
            throw new SweetMessageException("字段未配置，不能生成校验脚本！");
        //******************************************************************

        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(diScriptValidatorDTO.getRepId());
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree()
                .findDirectory(RepositoryUtil.getObjectId(abstractRepository, diScriptValidatorDTO.getDirId()));
        // 目录路径
        String directoryPath = directory.getPath();
        // 公共设置值转换流程名称
        String setPageValueTransName = diScriptValidatorDTO.getName() + "_set_page_value";
        // 计算分页数转换流程名称
        String queryTotalTransName = diScriptValidatorDTO.getName() + "_build_total";
        // 计算分页数转换流程名称
        String queryPageTransName = diScriptValidatorDTO.getName() + "_build_page";
        // 循环执行工作流程名称
        String loopExecuteJobName = diScriptValidatorDTO.getName() + "_loop_validate_execute";
        // 分页执行转换流程名称
        String executeByPageTransName = diScriptValidatorDTO.getName() + "_execute_page_validate";

        //******************************************************************
        // 创建计算总数转换流程
        TransMeta queryTotalTrans = ScriptUtils.creatQueryTotalTrans(queryTotalTransName, totalSql, validateDatabaseMeta);
        queryTotalTrans.setRepositoryDirectory(directory);
        queryTotalTrans.setName(queryTotalTransName);
        abstractRepository.save(queryTotalTrans, queryTotalTransName, null);
        //******************************************************************

        //******************************************************************
        // 创建计算分页转换流程
        TransMeta queryPageTrans = ScriptUtils.creatQueryPageTrans(queryPageTransName, platformDatabaseMeta);
        queryPageTrans.setRepositoryDirectory(directory);
        queryPageTrans.setName(queryPageTransName);
        abstractRepository.save(queryPageTrans, queryPageTransName, null);
        //******************************************************************

        //******************************************************************
        // 创建分页执行转换流程
        TransMeta executeByPageTrans = ScriptUtils.createExecuteValidateByPageTrans(executeByPageTransName, validateDatabaseMeta,
                validateSuccessDatabaseMeta, diScriptValidatorDTO.getValidateSuccessTableSchema(), diScriptValidatorDTO.getValidateSuccessTableName(),
                validateFailedDatabaseMeta, diScriptValidatorDTO.getValidateFailedTableSchema(), diScriptValidatorDTO.getValidateFailedTableName(),
                pageSql, fieldList, fieldValidationList, diScriptValidatorDTO.getCommitSize());
        executeByPageTrans.setRepositoryDirectory(directory);
        executeByPageTrans.setName(executeByPageTransName);
        abstractRepository.save(executeByPageTrans, executeByPageTransName, null);
        //******************************************************************

        //******************************************************************
        // 创建设置值转换流程
        TransMeta setValuesTrans = ScriptUtils.createSetValuesTrans(setPageValueTransName);
        setValuesTrans.setRepositoryDirectory(directory);
        setValuesTrans.setName(setPageValueTransName);
        abstractRepository.save(setValuesTrans, setPageValueTransName, null);
        //******************************************************************

        //******************************************************************
        // 创建循环分页执行工作流程
        JobMeta loopExecuteJob = ScriptUtils.createLoopExecuteJob(abstractRepository, loopExecuteJobName, directoryPath,
                setPageValueTransName, executeByPageTransName);
        loopExecuteJob.setRepositoryDirectory(directory);
        loopExecuteJob.setName(loopExecuteJobName);
        abstractRepository.save(loopExecuteJob, loopExecuteJobName, null);
        //******************************************************************

        //******************************************************************
        AbstractMeta a =  ScriptUtils.createPageExecuteMainJob(abstractRepository, diScriptValidatorDTO.getName(),
                directoryPath, queryTotalTransName, queryPageTransName, loopExecuteJobName, diScriptValidatorDTO.getParameterDefinitionList());
        a.setRepositoryDirectory(directory);
        a.setName(diScriptValidatorDTO.getName());
        abstractRepository.save(a, diScriptValidatorDTO.getName(), null);
        DiScriptVO diScriptVO = new DiScriptVO();
        ObjectId id;
        if (a instanceof TransMeta) {
            diScriptVO.setScriptType("1");
            id = abstractRepository.getTransformationID(diScriptValidatorDTO.getName(), directory);
        } else {
            id = abstractRepository.getJobId(diScriptValidatorDTO.getName(), directory);
            diScriptVO.setScriptType("0");
        }
        diScriptVO.setScriptId(id.getId());
        diScriptVO.setScriptName(a.getName());
        String rdiPath = a.getRepositoryDirectory().getPath();
        if (rdiPath.endsWith(FileUtil.separator)) {
            diScriptVO.setScriptPath(rdiPath.concat(a.getName()));
        } else {
            diScriptVO.setScriptPath(rdiPath.concat(FileUtil.separator).concat(a.getName()));
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.putOnce(DiScriptVO.PRIMARY_TRANS_NAME, executeByPageTransName);
        jsonObject.putOnce(DiScriptVO.SOURCE_OUTPUT_STEP_NAME, "校验表表输入");
        jsonObject.putOnce(DiScriptVO.INPUT_STEP_NAME, "正确数据表输出");
        jsonObject.putOnce(DiScriptVO.ERROR_INPUT_STEP_NAME, "错误数据表输出");
        diScriptVO.setScriptExtendedSetting(jsonObject);
        //******************************************************************
        return diScriptVO;
    }

    @Override
    public DiScriptVO generationIndicator(DiScriptIndicatorDTO diScriptIndicatorDTO) throws Exception {
        //******************************************************************
        // 检查指标配置
        if (null == diScriptIndicatorDTO.getPlatformDatabase())
            throw new SweetMessageException("数据中台数据连接不存在，不能生成指标脚本！");
        DatabaseMeta platformDatabaseMeta = new DatabaseMeta(this.dataBaseProviderService.getDataBaseXml(diScriptIndicatorDTO.getPlatformDatabase()));
        List<DiScriptIndicatorRuleDTO> diScriptIndicatorRuleDTOList = diScriptIndicatorDTO.getDiScriptIndicatorRuleDTOList();
        if (null == diScriptIndicatorRuleDTOList)
            throw new SweetMessageException("指标规则为空，不能生成指标脚本！");
        diScriptIndicatorRuleDTOList.forEach(ruleDTO -> {
            // 检查是否存在SQL
            String sql = ruleDTO.getSql();
            if (StrUtil.isEmpty(sql)) {
                throw new SweetMessageException("获取规则表SQL为空，不能生成指标脚本！");
            }
            String pageSql = ruleDTO.getPageSql();
            if (StrUtil.isEmpty(pageSql)) {
                throw new SweetMessageException("获取规则表分页SQL为空，不能生成指标脚本！");
            }
            String totalSql = ruleDTO.getTotalSql();
            if (StrUtil.isEmpty(totalSql)) {
                throw new SweetMessageException("获取规则表计算总量SQL为空，不能生成指标脚本！");
            }
            LinkedList<List<FieldValidation>> fieldValidationList = ruleDTO.getFieldValidationList();
            if (null == fieldValidationList || fieldValidationList.size() == 0) {
                throw new SweetMessageException("需要规则的字段未指定规则，不能生成指标脚本！");
            }
            DatasourceDTO ruleDatasource = ruleDTO.getRuleDatasource();
            if (null == ruleDatasource)
                throw new SweetMessageException("规则数据库未配置，不能生成指标脚本");
        });
        //******************************************************************

        AbstractRepository abstractRepository = RepositoryUtil.getAbstractRepository(diScriptIndicatorDTO.getRepId());
        RepositoryDirectoryInterface directory = abstractRepository.loadRepositoryDirectoryTree()
                .findDirectory(RepositoryUtil.getObjectId(abstractRepository, diScriptIndicatorDTO.getDirId()));
        // 目录路径
        String directoryPath = directory.getPath();
        // 公共设置值转换流程名称
        String setPageValueTransName = diScriptIndicatorDTO.getName() + "_set_page_value";
        // 计算分页数转换流程名称
        String queryTotalTransName = diScriptIndicatorDTO.getName() + "_build_total";
        // 计算分页数转换流程名称
        String queryPageTransName = diScriptIndicatorDTO.getName() + "_build_page";
        // 循环执行工作流程名称
        String loopExecuteJobName = diScriptIndicatorDTO.getName() + "_loop_validate_execute";
        // 分页执行转换流程名称
        String executeByPageTransName = diScriptIndicatorDTO.getName() + "_execute_page_validate";

        //******************************************************************
        // 创建计算总数转换流程
        TransMeta queryTotalTrans = ScriptUtils.creatIndicatorQueryTotalTrans(queryTotalTransName, diScriptIndicatorRuleDTOList);
        queryTotalTrans.setRepositoryDirectory(directory);
        queryTotalTrans.setName(queryTotalTransName);
        abstractRepository.save(queryTotalTrans, queryTotalTransName, null);
        //******************************************************************

        //******************************************************************
        // 创建计算分页转换流程
        TransMeta queryPageTrans = ScriptUtils.creatQueryPageTrans(queryPageTransName, platformDatabaseMeta);
        queryPageTrans.setRepositoryDirectory(directory);
        queryPageTrans.setName(queryPageTransName);
        abstractRepository.save(queryPageTrans, queryPageTransName, null);
        //******************************************************************

        //******************************************************************
        // 创建分页执行转换流程
        TransMeta executeByPageTrans = ScriptUtils.createExecuteIndicatorByPageTrans(executeByPageTransName, platformDatabaseMeta,
                diScriptIndicatorDTO.getValidateSuccessTableSchema(), diScriptIndicatorDTO.getValidateSuccessTableName(),
                diScriptIndicatorDTO.getValidateFailedTableSchema(), diScriptIndicatorDTO.getValidateFailedTableName(),
                diScriptIndicatorDTO.getCommitSize(), diScriptIndicatorDTO.getPkFieldList(), diScriptIndicatorDTO.getFieldList(),
                diScriptIndicatorRuleDTOList);
        executeByPageTrans.setRepositoryDirectory(directory);
        executeByPageTrans.setName(executeByPageTransName);
        abstractRepository.save(executeByPageTrans, executeByPageTransName, null);
        //******************************************************************

        //******************************************************************
        // 创建设置值转换流程
        TransMeta setValuesTrans = ScriptUtils.createSetValuesTrans(setPageValueTransName);
        setValuesTrans.setRepositoryDirectory(directory);
        setValuesTrans.setName(setPageValueTransName);
        abstractRepository.save(setValuesTrans, setPageValueTransName, null);
        //******************************************************************

        //******************************************************************
        // 创建循环分页执行工作流程
        JobMeta loopExecuteJob = ScriptUtils.createLoopExecuteJob(abstractRepository, loopExecuteJobName, directoryPath,
                setPageValueTransName, executeByPageTransName);
        loopExecuteJob.setRepositoryDirectory(directory);
        loopExecuteJob.setName(loopExecuteJobName);
        abstractRepository.save(loopExecuteJob, loopExecuteJobName, null);
        //******************************************************************

        //******************************************************************
        AbstractMeta a =  ScriptUtils.createPageExecuteMainJob(abstractRepository, diScriptIndicatorDTO.getName(),
                directoryPath, queryTotalTransName, queryPageTransName, loopExecuteJobName, diScriptIndicatorDTO.getParameterDefinitionList());
        a.setRepositoryDirectory(directory);
        a.setName(diScriptIndicatorDTO.getName());
        abstractRepository.save(a, diScriptIndicatorDTO.getName(), null);
        DiScriptVO diScriptVO = new DiScriptVO();
        ObjectId id;
        if (a instanceof TransMeta) {
            diScriptVO.setScriptType("1");
            id = abstractRepository.getTransformationID(diScriptIndicatorDTO.getName(), directory);
        } else {
            id = abstractRepository.getJobId(diScriptIndicatorDTO.getName(), directory);
            diScriptVO.setScriptType("0");
        }
        diScriptVO.setScriptId(id.getId());
        diScriptVO.setScriptName(a.getName());
        String rdiPath = a.getRepositoryDirectory().getPath();
        if (rdiPath.endsWith(FileUtil.separator)) {
            diScriptVO.setScriptPath(rdiPath.concat(a.getName()));
        } else {
            diScriptVO.setScriptPath(rdiPath.concat(FileUtil.separator).concat(a.getName()));
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.putOnce(DiScriptVO.PRIMARY_TRANS_NAME, executeByPageTransName);
        jsonObject.putOnce(DiScriptVO.SOURCE_OUTPUT_STEP_NAME, "校验表表输入");
        jsonObject.putOnce(DiScriptVO.INPUT_STEP_NAME, "正确数据表输出");
        jsonObject.putOnce(DiScriptVO.ERROR_INPUT_STEP_NAME, "错误数据表输出");
        diScriptVO.setScriptExtendedSetting(jsonObject);
        //******************************************************************
        return diScriptVO;
    }

    /**
     * 两个库中的表名
     */
    public static String source_tablename = "test";
    public static String target_tablename = "target";

    /**
     * 数据库连接信息,适用于DatabaseMeta其中 一个构造器DatabaseMeta(String xml)
     */
    public static final String[] databasesXML = {
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" + "<connection>" + "<name>10.1.10.188</name>"
                    + "<server>10.1.10.188</server>" + "<type>MYSQL</type>" + "<access>Native</access>"
                    + "<database>egd-kettle</database>" + "<port>3306</port>" + "<username>root</username>"
                    + "<password>123456</password>" + "</connection>",
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" + "<connection>" + "<name>10.1.10.144</name>"
                    + "<server>10.1.10.144</server>" + "<type>MSSQLNATIVE</type>" + "<access>Native</access>"
                    + "<database>kettle_db</database>" + "<port>1433</port>" + "<username>sa</username>"
                    + "<password>wiki2012..</password>" + "</connection>" };

    /**
     * 生成一个转化,把一个数据库中的数据转移到另一个数据库中,只有两个步骤,第一个是表输入,第二个是表插入与更新操作
     *
     * @return
     * @throws KettleXMLException
     */
    public TransMeta generateMyOwnTrans() throws KettleXMLException {
        TransMeta transMeta = new TransMeta();
        // 设置转化的名称
        transMeta.setName("insert_update");
        // 添加转换的数据库连接
        for (int i = 0; i < databasesXML.length; i++) {
            DatabaseMeta databaseMeta = new DatabaseMeta(databasesXML[i]);
            transMeta.addDatabase(databaseMeta);
        }
        // registry是给每个步骤生成一个标识Id用
        PluginRegistry registry = PluginRegistry.getInstance();
        // 第一个表输入步骤(TableInputMeta)
        TableInputMeta tableInput = new TableInputMeta();
        String tableInputPluginId = registry.getPluginId(StepPluginType.class, tableInput);
        // 给表输入添加一个DatabaseMeta连接数据库
        DatabaseMeta database_source = transMeta.findDatabase("10.1.10.144");
        tableInput.setDatabaseMeta(database_source);
        String select_sql = "SELECT ID, NAME FROM " + source_tablename;
        tableInput.setSQL(select_sql);
        // 添加TableInputMeta到转换中
        StepMeta tableInputMetaStep = new StepMeta(tableInputPluginId, "源表输入", tableInput);
        // 给步骤添加在spoon工具中的显示位置
        tableInputMetaStep.setDraw(true);
        tableInputMetaStep.setLocation(100, 100);
        transMeta.addStep(tableInputMetaStep);
        // ******************************************************************
        // 第二个步骤插入与更新
        InsertUpdateMeta insertUpdateMeta = new InsertUpdateMeta();
        String insertUpdateMetaPluginId = registry.getPluginId(StepPluginType.class, insertUpdateMeta);
        // 添加数据库连接
        DatabaseMeta database_kettle = transMeta.findDatabase("10.1.10.188");
        insertUpdateMeta.setDatabaseMeta(database_kettle);
        // 设置操作的表
        insertUpdateMeta.setTableName(target_tablename);
        // 设置用来查询的关键字
        insertUpdateMeta.setKeyLookup(new String[] { "ID" });
        insertUpdateMeta.setKeyStream(new String[] { "ID" });
        insertUpdateMeta.setKeyStream2(new String[] { "" });// 一定要加上
        insertUpdateMeta.setKeyCondition(new String[] { "=" });
        // 设置要更新的字段
        String[] updatelookup = { "ID", "NAME" };
        String[] updateStream = { "ID", "NAME" };
        Boolean[] updateOrNot = { false, true };
        insertUpdateMeta.setUpdateLookup(updatelookup);
        insertUpdateMeta.setUpdateStream(updateStream);
        insertUpdateMeta.setUpdate(updateOrNot);
        // 添加步骤到转换中
        StepMeta insertUpdateStep = new StepMeta(insertUpdateMetaPluginId, "目标插入或更新", insertUpdateMeta);
        insertUpdateStep.setDraw(true);
        insertUpdateStep.setLocation(250, 100);
        transMeta.addStep(insertUpdateStep);
        // ******************************************************************

        // ******************************************************************
        // 添加hop把两个步骤关联起来
        transMeta.addTransHop(new TransHopMeta(tableInputMetaStep, insertUpdateStep));
        return transMeta;
    }
}
