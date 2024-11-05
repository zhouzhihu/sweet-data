package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetapi.core.model.PageResult;
import com.egrand.sweetdata.api.service.SweetApiExecutor;
import com.egrand.sweetdata.core.enums.LogLevelEnum;
import com.egrand.sweetdata.core.enums.ModelTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.database.dto.BasicModelDTO;
import com.egrand.sweetdata.core.provider.database.dto.BasicModelMetaDataDTO;
import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
import com.egrand.sweetdata.core.provider.database.service.DatabaseQueryProviderService;
import com.egrand.sweetdata.core.provider.execute.IExecuteFactory;
import com.egrand.sweetdata.core.provider.repository.dto.RepositoryCategoryBaseDTO;
import com.egrand.sweetdata.core.provider.repository.service.RepositoryProviderService;
import com.egrand.sweetdata.core.provider.script.ScriptProviderService;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptGenerationDTO;
import com.egrand.sweetdata.core.provider.script.vo.DiScriptVO;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ModelMapper;
import com.egrand.sweetdata.web.mapper.ScriptMonitorMapper;
import com.egrand.sweetdata.web.mapper.ScriptRecordMapper;
import com.egrand.sweetdata.web.model.PageParams;
import com.egrand.sweetdata.web.model.RepositoryUrlInfo;
import com.egrand.sweetdata.web.model.dto.*;
import com.egrand.sweetdata.web.model.entity.*;
import com.egrand.sweetdata.web.service.*;
import com.egrand.sweetdata.web.service.schedule.ScriptSchedulerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;

@Service
public class ModelServiceImpl extends ServiceImpl<ModelMapper, Model> implements ModelService {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ModelMetaDataService modelMetaDataService;

    @Autowired
    private ModelTableService modelTableService;

    @Autowired
    private ModelSqlService modelSqlService;

    @Autowired
    private ModelFileService modelFileService;

    @Autowired
    private ModelInterfaceService modelInterfaceService;

    @Autowired
    private DataBaseProviderService dataBaseProviderService;

    @Autowired
    private DatabaseQueryProviderService databaseQueryProviderService;

    @Autowired
    private DatabaseService databaseService;

    @Autowired
    private SweetApiExecutor sweetApiExecutor;

    @Autowired
    private ScriptProviderService scriptProviderService;

    @Autowired
    private ModelUpdatePolicyService modelUpdatePolicyService;

    @Autowired
    private ScriptService scriptService;

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private RepositoryProviderService repositoryProviderService;

    @Autowired
    private ScriptSchedulerFactory scriptSchedulerFactory;

    @Autowired
    private IExecuteFactory executeFactory;

    @Autowired
    private QuartzService quartzService;

    @Autowired
    private ScriptMonitorMapper scriptMonitorMapper;

    @Autowired
    ScriptRecordMapper scriptRecordMapper;

    @Override
    public Model save(EgdUser egdUser, ModelSaveDTO modelSaveDTO) {
        Model model = BeanUtil.toBean(modelSaveDTO, Model.class);
        String modelId = StringUtil.generateUniqueId();
        model.setId(modelId);
        model.setAddTime(new Date());
        model.setAddUser(egdUser.getId());
        model.setEditTime(new Date());
        model.setEditUser(egdUser.getId());
        super.save(model);
        List<ModelMetaDataSaveDTO> modelMetaDataSaveDTOList = modelSaveDTO.getModelMetaDataSaveDTOList();
        if (null != modelMetaDataSaveDTOList && modelMetaDataSaveDTOList.size() != 0) {
            List<ModelMetaData> modelMetaDataList = new ArrayList<>();
            modelMetaDataSaveDTOList.forEach(modelMetaDataSaveDTO -> {
                ModelMetaData modelMetaData = BeanUtil.toBean(modelMetaDataSaveDTO, ModelMetaData.class);
                modelMetaData.setId(StringUtil.generateUniqueId());
                modelMetaData.setModelId(modelId);
                modelMetaDataList.add(modelMetaData);
            });
            this.modelMetaDataService.saveBatch(modelMetaDataList);
        }
        // 根据模型类型保存扩展表信息
        ModelTypeEnum modelTypeEnum = ModelTypeEnum.getEnum(model.getModelType());
        if (modelTypeEnum != null) {
            switch (modelTypeEnum) {
                case TABLE:
                    ModelTable modelTable = JSONUtil.toBean(modelSaveDTO.getExtendParams(), ModelTable.class);
                    modelTable.setModelId(model.getId());
                    this.modelTableService.save(modelTable);
                    break;
                case SQL:
                    ModelSql modelSql = JSONUtil.toBean(modelSaveDTO.getExtendParams(), ModelSql.class);
                    modelSql.setModelId(model.getId());
                    this.modelSqlService.save(modelSql);
                    break;
                case FILE:
                    ModelFile modelFile = JSONUtil.toBean(modelSaveDTO.getExtendParams(), ModelFile.class);
                    modelFile.setModelId(model.getId());
                    this.modelFileService.save(modelFile);
                    break;
                case INTERFACE:
                    ModelInterface modelInterface = JSONUtil.toBean(modelSaveDTO.getExtendParams(), ModelInterface.class);
                    modelInterface.setModelId(model.getId());
                    this.modelInterfaceService.save(modelInterface);
                    break;
            }
        }
        // 保存模型更新策略
        ModelUpdatePolicy modelUpdatePolicy = new ModelUpdatePolicy();
        modelUpdatePolicy.setModelId(model.getId());
        modelUpdatePolicy.setRunPolicy(ModelUpdatePolicy.RUN_POLICY_MANUAL);
        modelUpdatePolicy.setRunLogLevel(LogLevelEnum.DETAILED.getCode());
        modelUpdatePolicy.setUpdateMethod(ModelUpdatePolicy.UPDATE_METHOD_INCREMENT);
        modelUpdatePolicy.setUpdateRange(ModelUpdatePolicy.UPDATE_RANGE_DELETE + ","
                + ModelUpdatePolicy.UPDATE_RANGE_INCREMENT + ","
                + ModelUpdatePolicy.UPDATE_RANGE_MODIFY);
        modelUpdatePolicy.setIncrementMethod(ModelUpdatePolicy.INCREMENT_METHOD_FIELD);
        this.modelUpdatePolicyService.save(modelUpdatePolicy);
        return model;
    }

    @Override
    public List<Model> save(EgdUser egdUser, List<ModelSaveDTO> modelSaveDTOList) {
        List<Model> modelList = new ArrayList<>();
        for (ModelSaveDTO modelSaveDTO : modelSaveDTOList) {
            modelList.add(this.save(egdUser, modelSaveDTO));
        }
        return modelList;
    }

    @Override
    public Boolean update(EgdUser egdUser, String id, ModelUpdateDTO modelUpdateDTO) {
        Model model = super.getById(id);
        if (model == null) {
            throw new SweetMessageException("数据模型不存在");
        }
        model.setEditTime(new Date());
        model.setEditUser(egdUser.getId());
        BeanUtil.copyProperties(modelUpdateDTO, model, new CopyOptions().setIgnoreNullValue(true));
        super.updateById(model);
        List<ModelMetaDataUpdateDTO> modelMetaDataUpdateDTOList = modelUpdateDTO.getModelMetaDataUpdateDTOList();
        if (null != modelMetaDataUpdateDTOList && modelMetaDataUpdateDTOList.size() != 0) {
            // 计算需要删除数据模型结构
            List<String> delModelMetaDataIdList = new ArrayList<>();
            List<ModelMetaData> modelMetaDataList = this.modelMetaDataService.listByModelId(egdUser, id);
            modelMetaDataList.forEach(modelMetaData -> {
                boolean isHave = false;
                for (int i = 0; i < modelMetaDataUpdateDTOList.size(); i++) {
                    ModelMetaDataUpdateDTO modelMetaDataUpdateDTO = modelMetaDataUpdateDTOList.get(i);
                    if (modelMetaData.getId().equals(modelMetaDataUpdateDTO.getId()))
                        isHave = true;
                }
                if (!isHave) {
                    delModelMetaDataIdList.add(modelMetaData.getId());
                }
            });
            this.modelMetaDataService.removeByIds(delModelMetaDataIdList);
            // 计算需要更新和增加的数据模型结构
            List<ModelMetaData> addModelMetaDataList = new ArrayList<>();
            modelMetaDataUpdateDTOList.forEach(modelMetaDataUpdateDTO -> {
                if (StrUtil.isNotEmpty(modelMetaDataUpdateDTO.getId())) {
                    // 存在则更新数据模型结构
                    ModelMetaData modelMetaData = this.modelMetaDataService.getById(modelMetaDataUpdateDTO.getId());
                    if (null != modelMetaData) {
                        BeanUtil.copyProperties(modelMetaDataUpdateDTO, modelMetaData, new CopyOptions().setIgnoreNullValue(true));
                        this.modelMetaDataService.updateById(modelMetaData);
                    }
                } else {
                    // 不存在则增加数据模型结构
                    ModelMetaData modelMetaData = BeanUtil.toBean(modelMetaDataUpdateDTO, ModelMetaData.class);
                    modelMetaData.setId(StringUtil.generateUniqueId());
                    modelMetaData.setModelId(id);
                    addModelMetaDataList.add(modelMetaData);
                }
            });
            this.modelMetaDataService.saveBatch(addModelMetaDataList);
        } else {
            this.modelMetaDataService.deleteByModelId(egdUser, id);
        }
        return true;
    }

    @Override
    public Boolean delete(EgdUser egdUser, List<String> ids) {
        super.removeByIds(ids);
        ids.forEach(id -> this.modelMetaDataService.deleteByModelId(egdUser, id));
        return true;
    }

    @Override
    public List<Model> list(EgdUser egdUser) {
        return super.list();
    }

    @Override
    public String getCreateTableDDL(EgdUser egdUser, String id) {
        Model model = super.getById(id);
        List<ModelMetaData> modelMetaDataList = this.modelMetaDataService.listByModelId(egdUser, id);
        if (null == model || null == modelMetaDataList || modelMetaDataList.size() == 0)
            throw new SweetMessageException("查找模型不存在，执行失败！");
        BasicModelDTO basicModelDTO = this.parseModelToBasicModel(model, modelMetaDataList);
        Database database = this.databaseService.loadByDataSourceCode(model.getDatabaseCode());
        if (database == null)
            throw new SweetMessageException("数据连接不存在");
        try {
            return this.dataBaseProviderService.getCreateTableDDL(database.toDatasourceDTO(), basicModelDTO);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public Boolean executeCreateDDL(EgdUser egdUser, String id) {
        Model model = super.getById(id);
        if (null == model)
            throw new SweetMessageException("查找模型不存在，执行失败！");
        Database database = this.databaseService.loadByDataSourceCode(model.getDatabaseCode());
        if (database == null)
            throw new SweetMessageException("数据连接不存在");
        String ddl = this.getCreateTableDDL(egdUser, id);
        try {
            return this.dataBaseProviderService.executeCreateDDL(database.toDatasourceDTO(), ddl);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public Boolean executeCreateDDL(EgdUser egdUser, String id, String ddl) {
        Model model = super.getById(id);
        if (null == model)
            throw new SweetMessageException("查找模型不存在，执行失败！");
        Database database = this.databaseService.loadByDataSourceCode(model.getDatabaseCode());
        if (database == null)
            throw new SweetMessageException("数据连接不存在");
        try {
            return this.dataBaseProviderService.executeCreateDDL(database.toDatasourceDTO(), ddl);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public IPage<Model> getPageByCategory(EgdUser egdUser, Page<Model> page, String categoryId) {
        LambdaQueryWrapper<Model> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Model::getProjectCategoryId, categoryId);
        return this.baseMapper.selectPage(page, queryWrapper);
    }

    @Override
    public List<Model> listByCategory(EgdUser egdUser, String categoryId) {
        LambdaQueryWrapper<Model> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Model::getProjectCategoryId, categoryId);
        return super.list(queryWrapper);
    }

    @Override
    public IPage<Model> getPageByProject(EgdUser egdUser, Page<Model> page, String projectId) {
        return this.modelMapper.getPageByProject(page, projectId);
    }

    @Override
    public List<Map<String, Object>> listModelData(EgdUser egdUser, String id) {
        Model model = super.getById(id);
        List<ModelMetaData> modelMetaDataList = this.modelMetaDataService.listByModelId(egdUser, id);
        if (null == model || null == modelMetaDataList || modelMetaDataList.size() == 0)
            throw new SweetMessageException("查找模型不存在，执行失败！");
        String sql = this.getModelSelectSQL(model, modelMetaDataList);
        try {
            return databaseQueryProviderService.preViewList(model.getDatabaseCode(), sql);
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public PageResult getModelDataPage(EgdUser egdUser, String id, PageParams pageParams) {
        Model model = super.getById(id);
        List<ModelMetaData> modelMetaDataList = this.modelMetaDataService.listByModelId(egdUser, id);
        if (null == model || null == modelMetaDataList || modelMetaDataList.size() == 0)
            throw new SweetMessageException("查找模型不存在，执行失败！");
        String sql = this.getModelSelectSQL(model, modelMetaDataList);
        try {
            PageResult pageResult = (PageResult) databaseQueryProviderService.preViewPage(model.getDatabaseCode(), sql,
                    pageParams.getPage(), pageParams.getLimit());
            Map<String, Object> colMapping = new HashMap<>();
            modelMetaDataList.forEach(modelMetaData -> {
                colMapping.put(modelMetaData.getColumnName(), modelMetaData.getColumnChineseName());
            });
            pageResult.setExtra(colMapping);
            return pageResult;
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public List<String> runScript(EgdUser egdUser, ModelInterfaceRunDTO modelInterfaceRunDTO) {
        String script = modelInterfaceRunDTO.getScript();
        String runArgs = modelInterfaceRunDTO.getRunArgs();
        if (StrUtil.isEmpty(script))
            throw new SweetMessageException("模型脚本为空，执行失败！");
        try {
            PageResult pageResult;
            if (StrUtil.isEmpty(runArgs))
                pageResult = (PageResult) this.sweetApiExecutor.execute(script);
            else
                pageResult = (PageResult) this.sweetApiExecutor.execute(modelInterfaceRunDTO.getScript(), JSONUtil.toBean(JSONUtil.parseObj(runArgs), Map.class));
            if (null == pageResult || null == pageResult.getRecords() || pageResult.getRecords().size() == 0)
                return new ArrayList<>();
            List<Map<String, Object>> result = pageResult.getRecords();
            return new ArrayList<>(result.get(0).keySet());
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public List<String> runScript(EgdUser egdUser, String id) {
        ModelInterface modelInterface = this.modelInterfaceService.loadByModelId(egdUser, id);
        if (null == modelInterface)
            throw new SweetMessageException("查找模型不存在，执行失败！");
        ModelInterfaceRunDTO modelInterfaceRunDTO = new ModelInterfaceRunDTO();
        modelInterfaceRunDTO.setScript(modelInterface.getScript());
        modelInterfaceRunDTO.setRunArgs(modelInterface.getRunArgs());
        return this.runScript(egdUser, modelInterfaceRunDTO);
    }

    @Override
    public Script getModelScript(EgdUser egdUser, String id) {
        return this.scriptService.getModelScript(egdUser, id);
    }

    @Override
    public Boolean runModelScript(EgdUser egdUser, String id) {
        // 查询转换信息
        Script script = this.getModelScript(egdUser, id);
        if (null == script)
            throw new SweetMessageException("未找到执行的脚本任务，执行错误！");
        ScriptMonitor kScriptMonitor = this.scriptMonitorMapper.selectBySid(script.getId());
        if (kScriptMonitor == null) {
            kScriptMonitor = new ScriptMonitor();
            kScriptMonitor.setId(StringUtil.generateUniqueId());
            kScriptMonitor.setMonitorFail(0);
            kScriptMonitor.setMonitorSuccess(0);
            kScriptMonitor.setMonitorScriptId(script.getId());
            kScriptMonitor.setAddTime(new Date());
            kScriptMonitor.setAddUser(egdUser.getId());
            kScriptMonitor.setEditTime(new Date());
            kScriptMonitor.setEditUser(egdUser.getId());
            scriptMonitorMapper.insert(kScriptMonitor);
        } else {
            kScriptMonitor.setEditTime(new Date());
            kScriptMonitor.setEditUser(egdUser.getId());
            scriptMonitorMapper.updateById(kScriptMonitor);
        }
        this.executeFactory.execute(script, new Date(), null);
        return true;
    }

    @Override
    public ScriptMonitor getModelScriptMonitor(EgdUser egdUser, String id) {
        // 查询转换信息
        Script script = this.getModelScript(egdUser, id);
        if (null == script)
            throw new SweetMessageException("未找到执行的脚本任务，执行错误！");
        return this.scriptMonitorMapper.selectBySid(script.getId());
    }

    @Override
    public List<ScriptRecord> getModelScriptMonitorRecord(EgdUser egdUser, String id) {
        // 查询转换信息
        Script script = this.getModelScript(egdUser, id);
        if (null == script)
            throw new SweetMessageException("未找到执行的脚本任务，执行错误！");
        ScriptRecord scriptRecord = new ScriptRecord();
        scriptRecord.setRecordScriptId(script.getId());
        return this.scriptRecordMapper.selectAllBySid(scriptRecord);
    }

    @Override
    public ModelUpdatePolicy getModelUpdatePolicy(EgdUser egdUser, String id) {
        ModelUpdatePolicy modelUpdatePolicy = this.modelUpdatePolicyService.loadByModelId(egdUser, id);
        Repository repository = this.repositoryService.loadById(modelUpdatePolicy.getRepositoryId());
        if (null != repository)
            modelUpdatePolicy.setRepositoryName(repository.getRepName());
        RepositoryCategoryBaseDTO repositoryCategoryBaseDTO = new RepositoryCategoryBaseDTO();
        repositoryCategoryBaseDTO.setRepId(modelUpdatePolicy.getRepositoryId());
        repositoryCategoryBaseDTO.setDirId(modelUpdatePolicy.getDirId());
        try {
            if (StrUtil.isNotEmpty(modelUpdatePolicy.getRepositoryId()) && StrUtil.isNotEmpty(modelUpdatePolicy.getDirId())) {
                List<String> resultList = this.repositoryProviderService.getCategory(repositoryCategoryBaseDTO);
                if (null != resultList && resultList.size() == 3)
                    modelUpdatePolicy.setDirName(resultList.get(1));
            }
        } catch (Exception e) {
            throw new SweetMessageException("资源库目录查询异常，执行失败！");
        }
        return modelUpdatePolicy;
    }

    @Override
    public Boolean updateModelUpdatePolicy(EgdUser egdUser, String id, ModelUpdatePolicyUpdateDTO modelUpdatePolicyUpdateDTO) {
        ModelUpdatePolicy modelUpdatePolicy = this.modelUpdatePolicyService.loadByModelId(egdUser, id);
        BeanUtil.copyProperties(modelUpdatePolicyUpdateDTO, modelUpdatePolicy, new CopyOptions().setIgnoreNullValue(true));
        UpdateWrapper<ModelUpdatePolicy> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("model_id",id);
        return this.modelUpdatePolicyService.update(modelUpdatePolicy, updateWrapper);
    }

    @Override
    @Transactional
    public DiScriptVO generateScript(EgdUser egdUser, String id) {
        Model model = super.getById(id);
        List<ModelMetaData> modelMetaDataList = this.modelMetaDataService.listByModelId(egdUser, id);
        if (null == model || null == modelMetaDataList || modelMetaDataList.size() == 0)
            throw new SweetMessageException("查找模型不存在，执行失败！");
        ModelTypeEnum modelTypeEnum = ModelTypeEnum.getEnum(model.getModelType());
        if (null == modelTypeEnum)
            throw new SweetMessageException("模型类型错误，请检查模型类型是否配置正确！");
        ModelUpdatePolicy modelUpdatePolicy = this.modelUpdatePolicyService.loadByModelId(egdUser, id);
        if (null == modelUpdatePolicy)
            throw new SweetMessageException("模型更新策略不存在，执行失败！");
        String repId = modelUpdatePolicy.getRepositoryId();
        if (StrUtil.isEmpty(repId))
            throw new SweetMessageException("模型更新策略资源库未设置，执行失败！");
        String dirId = modelUpdatePolicy.getDirId();
        if (StrUtil.isEmpty(dirId))
            throw new SweetMessageException("模型更新策略资源目录未设置，执行失败！");
        String compareField = modelUpdatePolicy.getCompareField();
        if (StrUtil.isEmpty(compareField))
            throw new SweetMessageException("模型更新策略匹配列未设置，执行失败！");

        //******************************************************************
        Script script = this.scriptService.getModelScript(egdUser, id);
        if (null != script) {
            // 删除模型执行脚本
            this.scriptService.delModelScript(egdUser, id);
            // 删除资源库脚本
            try {
                this.scriptProviderService.delete(script.getScriptRepositoryId(), script.getScriptId(), script.getScriptType());
            } catch (Exception e) {
                throw new SweetMessageException("删除资源库脚本失败！");
            }
            // 移除周期性任务
            if (StrUtil.isNotEmpty(script.getScriptQuartz()))
                this.scriptSchedulerFactory.removeJob(script);
        }
        //******************************************************************

        //******************************************************************
        // 设置基础信息
        DiScriptGenerationDTO diScriptGenerationDTO = new DiScriptGenerationDTO();
        diScriptGenerationDTO.setRepId(repId);
        diScriptGenerationDTO.setDirId(dirId);
        diScriptGenerationDTO.setSyncIncrementData(modelUpdatePolicy.syncStatus(ModelUpdatePolicy.UPDATE_RANGE_INCREMENT));
        diScriptGenerationDTO.setSyncModifyData(modelUpdatePolicy.syncStatus(ModelUpdatePolicy.UPDATE_RANGE_MODIFY));
        diScriptGenerationDTO.setSyncDeleteData(modelUpdatePolicy.syncStatus(ModelUpdatePolicy.UPDATE_RANGE_DELETE));
        diScriptGenerationDTO.setName(model.getModelName() + "[数据同步脚本]");
        diScriptGenerationDTO.setModelType(model.getModelType());
        // 设置字段列
        List<String> fieldList = new ArrayList<>();
        modelMetaDataList.forEach(modelMetaData -> fieldList.add(modelMetaData.getColumnName()));
        diScriptGenerationDTO.setFieldList(fieldList);
        // 设置匹配字段列
        diScriptGenerationDTO.setMatchFieldList(Arrays.asList(StrUtil.split(compareField, ",")));
        // 设置EtlSQL
        // TODO 要根据SQL变量填充SQL语句，例如：最后更新时间等
        diScriptGenerationDTO.setSourceEtlSql(model.getColumnEtlSql());
        //******************************************************************

        //******************************************************************
        // 查找目标数据连接
        Map<String, DatasourceDTO> datasourceDTOMap = new HashMap<>();
        Database targetDatabase = this.databaseService.loadByDataSourceCode(model.getDatabaseCode());
        if (null == targetDatabase)
            throw new SweetMessageException("模型目标数据库配置错误！");
        diScriptGenerationDTO.setTargetDatabaseCode(targetDatabase.getName());
        diScriptGenerationDTO.setTargetTableSchema(model.getTableSchema());
        diScriptGenerationDTO.setTargetTableName(model.getTableName());
        datasourceDTOMap.put("target", targetDatabase.toDatasourceDTO());
        //******************************************************************

        //******************************************************************
        // 查找源数据连接
        String sourceDatabaseCode = "";
        switch (modelTypeEnum) {
            case TABLE:
                ModelTable modelTable = this.modelTableService.loadByModelId(egdUser, id);
                sourceDatabaseCode = modelTable.getDataSourceName();
                break;
            case SQL:
                ModelSql modelSql = this.modelSqlService.loadByModelId(egdUser, id);
                sourceDatabaseCode = modelSql.getDataSourceName();
                break;
        }
        Database sourceDatabase = this.databaseService.loadByDataSourceCode(sourceDatabaseCode);
        if (null == sourceDatabase)
            throw new SweetMessageException("模型源数据库配置错误！");
        diScriptGenerationDTO.setSourceDatabaseCode(sourceDatabase.getName());
        datasourceDTOMap.put("source", sourceDatabase.toDatasourceDTO());
        // 设置所有数据连接
        diScriptGenerationDTO.setDatasourceDTOList(datasourceDTOMap);
        //******************************************************************

        try {
            // 生成脚本
            DiScriptVO diScriptVO = this.scriptProviderService.generation(diScriptGenerationDTO);
            // 添加脚本任务
            Script newScript = this.scriptService.addModelScript(egdUser, model.getId(), modelUpdatePolicy.getRepositoryId(), diScriptVO.getScriptId(),
                    diScriptVO.getScriptName(), "1", diScriptVO.getScriptPath(),
                    modelUpdatePolicy.getScriptQuartz(), modelUpdatePolicy.getRunLogLevel());
            // 添加定时任务
            if (null != newScript) {
                // 查询定时策略
                Quartz quartz = this.quartzService.getById(newScript.getScriptQuartz());
                if (quartz != null) {
                    if (StringUtil.hasText(quartz.getQuartzCron())) {
                        // 添加定时任务
                        this.scriptSchedulerFactory.addCronJob(newScript, quartz.getQuartzCron());
                    }
                }
            }
            return diScriptVO;
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public RepositoryUrlInfo getEncryptionUrl(EgdUser egdUser, String id) {
        Script script = this.getModelScript(egdUser, id);
        if (null == script)
            throw new SweetMessageException("未查找到模型的脚本任务！");
        return this.repositoryService.getEncryptionUrl(script.getScriptRepositoryId(), Integer.valueOf(script.getScriptType()), script.getScriptId());
    }

    /**
     * 获取模型
     * @param model
     * @param modelMetaDataList
     * @return
     */
    private String getModelSelectSQL(Model model, List<ModelMetaData> modelMetaDataList) {
        String schema = model.getTableSchema();
        String tableName = model.getTableName();
        StringBuilder stringBuilder = new StringBuilder("select ");
        for (int i = 0, size = modelMetaDataList.size(); i < size; i++) {
            stringBuilder.append(modelMetaDataList.get(i).getColumnName() + ",");
        }
        stringBuilder.deleteCharAt(stringBuilder.length() - 1);
        if (StringUtils.isEmpty(schema)) {
            stringBuilder.append(" from  " + tableName);
        } else {
            stringBuilder.append(" from  " + schema + "." + tableName);
        }
        return stringBuilder.toString();
    }

    /**
     * 模型转换为BasicModelDTO
     * @param model 模型实体
     * @param modelMetaDataList 模型结构
     * @return
     */
    private BasicModelDTO parseModelToBasicModel(Model model, List<ModelMetaData> modelMetaDataList) {
        BasicModelDTO basicModelDTO = new BasicModelDTO();
        basicModelDTO.setTableSchema(model.getTableSchema());
        basicModelDTO.setTableName(model.getTableName());
        List<BasicModelMetaDataDTO> basicModelMetaDataDTOList = new ArrayList<>();
        for (ModelMetaData modelMetaData : modelMetaDataList) {
            BasicModelMetaDataDTO basicModelMetaDataDTO = new BasicModelMetaDataDTO();
            basicModelMetaDataDTO.setColumnName(modelMetaData.getColumnName());
            basicModelMetaDataDTO.setColumnChineseName(modelMetaData.getColumnChineseName());
            basicModelMetaDataDTO.setColumnType(modelMetaData.getColumnType());
            basicModelMetaDataDTO.setColumnLength(modelMetaData.getColumnLength());
            basicModelMetaDataDTO.setColumnPrecision(modelMetaData.getColumnPrecision());
            basicModelMetaDataDTO.setColumnDescription(modelMetaData.getColumnDescription());
            basicModelMetaDataDTO.setIsPk(modelMetaData.getIsPk());
            basicModelMetaDataDTO.setUseAutoinc(modelMetaData.getUseAutoinc());
            basicModelMetaDataDTOList.add(basicModelMetaDataDTO);
        }
        basicModelDTO.setModelMetaDataList(basicModelMetaDataDTOList);
        return basicModelDTO;
    }
}
