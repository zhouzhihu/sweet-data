package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetapi.core.model.PageResult;
import com.egrand.sweetdata.api.service.SweetApiExecutor;
import com.egrand.sweetdata.core.enums.LogLevelEnum;
import com.egrand.sweetdata.core.enums.ModelTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.mybatis.CriteriaQuery;
import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
import com.egrand.sweetdata.core.provider.database.service.DatabaseQueryProviderService;
import com.egrand.sweetdata.core.provider.script.FieldValidation;
import com.egrand.sweetdata.core.provider.script.FieldValidationService;
import com.egrand.sweetdata.core.provider.script.ParameterDefinition;
import com.egrand.sweetdata.core.provider.script.ScriptProviderService;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptGenerationDTO;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptValidatorDTO;
import com.egrand.sweetdata.core.provider.script.vo.DiScriptVO;
import com.egrand.sweetdata.core.utils.Constant;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ModelMapper;
import com.egrand.sweetdata.core.page.PageParams;
import com.egrand.sweetdata.web.model.RepositoryUrlInfo;
import com.egrand.sweetdata.web.model.dto.*;
import com.egrand.sweetdata.web.model.entity.*;
import com.egrand.sweetdata.web.model.vo.ModelVO;
import com.egrand.sweetdata.web.model.vo.RuleVO;
import com.egrand.sweetdata.web.service.*;
import com.egrand.sweetdata.web.service.factory.ModelDiScriptGenerateService;
import com.egrand.sweetdata.web.service.factory.ModelDiScriptGenerateServiceFactory;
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
    private DatabaseService databaseService;

    @Autowired
    private DatabaseQueryProviderService databaseQueryProviderService;

    @Autowired
    private DataBaseProviderService dataBaseProviderService;

    @Autowired
    private SweetApiExecutor sweetApiExecutor;

    @Autowired
    private ScriptProviderService scriptProviderService;

    @Autowired
    private ModelUpdatePolicyService modelUpdatePolicyService;

    @Autowired
    private ModelValidatePolicyService modelValidatePolicyService;

    @Autowired
    private ModelMetaDataRuleService modelMetaDataRuleService;

    @Autowired
    private RuleService ruleService;

    @Autowired
    private ScriptService scriptService;

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private ScriptSchedulerFactory scriptSchedulerFactory;

    @Autowired
    private QuartzService quartzService;

    @Autowired
    private ModelDiScriptGenerateServiceFactory modelDiScriptGenerateServiceFactory;

    @Override
    @Transactional
    public Model save(EgdUser egdUser, ModelSaveDTO modelSaveDTO) {
        Model model = BeanUtil.toBean(modelSaveDTO, Model.class);
        model.setAddTime(new Date());
        model.setAddUser(egdUser.getId());
        model.setAddUserName(egdUser.getNickname());
        model.setEditTime(new Date());
        model.setEditUser(egdUser.getId());
        model.setEditUserName(egdUser.getNickname());
        super.save(model);
        List<ModelMetaDataSaveDTO> modelMetaDataSaveDTOList = modelSaveDTO.getModelMetaDataSaveDTOList();
        List<ModelMetaData> modelMetaDataList = new ArrayList<>();
        if (null != modelMetaDataSaveDTOList && modelMetaDataSaveDTOList.size() != 0) {
            modelMetaDataSaveDTOList.forEach(modelMetaDataSaveDTO -> {
                ModelMetaData modelMetaData = BeanUtil.toBean(modelMetaDataSaveDTO, ModelMetaData.class);
                modelMetaData.setModelId(model.getId());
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
        // 物理化实体表
        Database database = this.databaseService.loadByDataSourceCode(model.getDatabaseCode());
        if (database == null)
            throw new SweetMessageException("数据连接不存在");
        try {
            this.dataBaseProviderService.executeCreateDDL(database.toDatasourceDTO(), model.parseModelToBasicModel(modelMetaDataList));
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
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
    @Transactional
    public Boolean update(EgdUser egdUser, Long id, ModelUpdateDTO modelUpdateDTO) {
        Model model = super.getById(id);
        if (model == null) {
            throw new SweetMessageException("数据模型不存在");
        }
        model.setEditTime(new Date());
        model.setEditUser(egdUser.getId());
        BeanUtil.copyProperties(modelUpdateDTO, model, new CopyOptions().setIgnoreNullValue(true));
        super.updateById(model);
        List<ModelMetaDataUpdateDTO> modelMetaDataUpdateDTOList = modelUpdateDTO.getModelMetaDataUpdateDTOList();
        List<ModelMetaData> allModelMetaDataList = new ArrayList<>();
        if (null != modelMetaDataUpdateDTOList && modelMetaDataUpdateDTOList.size() != 0) {
            // 计算需要删除数据模型结构
            List<Long> delModelMetaDataIdList = new ArrayList<>();
            List<ModelMetaData> modelMetaDataList = this.modelMetaDataService.listByModelId(egdUser, id);
            modelMetaDataList.forEach(modelMetaData -> {
                boolean isHave = false;
                for (int i = 0; i < modelMetaDataUpdateDTOList.size(); i++) {
                    ModelMetaDataUpdateDTO modelMetaDataUpdateDTO = modelMetaDataUpdateDTOList.get(i);
                    if (null != modelMetaDataUpdateDTO.getId() && modelMetaData.getId().longValue() == modelMetaDataUpdateDTO.getId().longValue())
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
                if (null != modelMetaDataUpdateDTO.getId()) {
                    // 存在则更新数据模型结构
                    ModelMetaData modelMetaData = this.modelMetaDataService.getById(modelMetaDataUpdateDTO.getId());
                    if (null != modelMetaData) {
                        BeanUtil.copyProperties(modelMetaDataUpdateDTO, modelMetaData, new CopyOptions().setIgnoreNullValue(true));
                        this.modelMetaDataService.updateById(modelMetaData);
                        allModelMetaDataList.add(modelMetaData);
                    }
                } else {
                    // 不存在则增加数据模型结构
                    ModelMetaData modelMetaData = BeanUtil.toBean(modelMetaDataUpdateDTO, ModelMetaData.class);
                    modelMetaData.setModelId(id);
                    addModelMetaDataList.add(modelMetaData);
                    allModelMetaDataList.add(modelMetaData);
                }
            });
            this.modelMetaDataService.saveBatch(addModelMetaDataList);
        } else {
            this.modelMetaDataService.deleteByModelId(egdUser, id);
        }
        // 根据模型类型更新扩展表信息
        ModelTypeEnum modelTypeEnum = ModelTypeEnum.getEnum(model.getModelType());
        if (modelTypeEnum != null) {
            switch (modelTypeEnum) {
                case TABLE:
                    ModelTable newModelTable = JSONUtil.toBean(modelUpdateDTO.getExtendParams(), ModelTable.class);
                    this.modelTableService.updateByModelId(egdUser, model.getId(), newModelTable);
                    break;
                case SQL:
                    ModelSql modelSql = JSONUtil.toBean(modelUpdateDTO.getExtendParams(), ModelSql.class);
                    this.modelSqlService.updateByModelId(egdUser, model.getId(), modelSql);
                    break;
                case FILE:
                    ModelFile modelFile = JSONUtil.toBean(modelUpdateDTO.getExtendParams(), ModelFile.class);
                    this.modelFileService.updateByModelId(egdUser, model.getId(), modelFile);
                    break;
                case INTERFACE:
                    ModelInterface modelInterface = JSONUtil.toBean(modelUpdateDTO.getExtendParams(), ModelInterface.class);
                    this.modelInterfaceService.updateByModelId(egdUser, model.getId(), modelInterface);
                    break;
            }
        }
        // 物理化实体表
        Database database = this.databaseService.loadByDataSourceCode(model.getDatabaseCode());
        if (database == null)
            throw new SweetMessageException("数据连接不存在");
        try {
            this.dataBaseProviderService.executeCreateDDL(database.toDatasourceDTO(), model.parseModelToBasicModel(allModelMetaDataList));
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
        return true;
    }

    @Override
    @Transactional
    public Boolean delete(EgdUser egdUser, List<Long> ids) {
        ids.forEach(id -> this.delete(egdUser, id));
        return true;
    }

    @Override
    public ModelVO getById(EgdUser egdUser, Long id) {
        // 加载模型基本信息
        Model model = this.getById(id);
        if (model == null) {
            throw new SweetMessageException("数据模型不存在");
        }
        ModelVO modelVO = new ModelVO();
        modelVO.setModelId(id);
        BeanUtil.copyProperties(model, modelVO, new CopyOptions().setIgnoreNullValue(true));
        // 加载模型结构信息
        List<ModelMetaData> modelMetaDataList = this.modelMetaDataService.listByModelId(egdUser, id);
        if (null != modelMetaDataList && modelMetaDataList.size() != 0) {
            List<ModelMetaDataUpdateDTO> modelMetaDataUpdateDTOList = new ArrayList<>();
            modelMetaDataList.forEach(modelMetaData -> {
                ModelMetaDataUpdateDTO modelMetaDataUpdateDTO = new ModelMetaDataUpdateDTO();
                BeanUtil.copyProperties(modelMetaData, modelMetaDataUpdateDTO, new CopyOptions().setIgnoreNullValue(true));
                modelMetaDataUpdateDTOList.add(modelMetaDataUpdateDTO);
            });
            modelVO.setModelMetaDataUpdateDTOList(modelMetaDataUpdateDTOList);
        }
        // 加载模型扩展信息
        ModelTypeEnum modelTypeEnum = ModelTypeEnum.getEnum(model.getModelType());
        if (modelTypeEnum != null) {
            switch (modelTypeEnum) {
                case TABLE:
                    ModelTable modelTable = this.modelTableService.loadByModelId(egdUser, id);
                    modelVO.setExtendParams(JSONUtil.parseObj(modelTable));
                    break;
                case SQL:
                    ModelSql modelSql = this.modelSqlService.loadByModelId(egdUser, id);
                    modelVO.setExtendParams(JSONUtil.parseObj(modelSql));
                    break;
                case FILE:
                    ModelFile modelFile = this.modelFileService.loadByModelId(egdUser, id);
                    modelVO.setExtendParams(JSONUtil.parseObj(modelFile));
                    break;
                case INTERFACE:
                    ModelInterface modelInterface = this.modelInterfaceService.loadByModelId(egdUser, id);
                    modelVO.setExtendParams(JSONUtil.parseObj(modelInterface));
                    break;
            }
        }
        return modelVO;
    }

    @Transactional
    public void delete(EgdUser egdUser, Long id) {
        Model model = super.getById(id);
        if (model == null) {
            throw new SweetMessageException("数据模型不存在");
        }
        // 删除模型结构
        this.modelMetaDataService.deleteByModelId(egdUser, id);
        // 删除模型扩展表
        ModelTypeEnum modelTypeEnum = ModelTypeEnum.getEnum(model.getModelType());
        if (modelTypeEnum != null) {
            switch (modelTypeEnum) {
                case TABLE:
                    this.modelTableService.removeByModelId(egdUser, id);
                    break;
                case SQL:
                    this.modelSqlService.removeByModelId(egdUser, id);
                    break;
                case FILE:
                    this.modelFileService.removeByModelId(egdUser, id);
                    break;
                case INTERFACE:
                    this.modelInterfaceService.removeByModelId(egdUser, id);
                    break;
            }
        }
        // 删除模型更新策略
        this.modelUpdatePolicyService.removeByModelId(egdUser, id);
        // 删除实体表
        Database sourceDatabase = this.databaseService.loadByDataSourceCode(model.getDatabaseCode());
        if (null == sourceDatabase)
            throw new SweetMessageException("模型源数据库配置错误！");
        try {
            this.dataBaseProviderService.dropTable(sourceDatabase.toDatasourceDTO(), model.getTableSchema(), model.getTableName());
        } catch (Exception e) {
            throw new SweetMessageException("数据库删除失败！");
        }
        // 删除模型执行脚本
        try {
            this.scriptService.delModelScript(egdUser, id, Script.MODEL_SCRIPT_TYPE_UPDATE);
            this.scriptService.delModelScript(egdUser, id, Script.MODEL_SCRIPT_TYPE_VALIDATE);
        } catch (Exception e) {
            throw new SweetMessageException("删除模型执行脚本失败！");
        }
        // 删除模型
        super.removeById(id);
    }

    @Override
    public List<Model> list(EgdUser egdUser) {
        return super.list();
    }

    @Override
    public IPage<Model> getPageByCategory(EgdUser egdUser, PageParams<Model> pageParams, Long categoryId) {
        CriteriaQuery criteriaQuery = pageParams.getQueryWrapper(new CriteriaQuery<>());
        criteriaQuery.eq("project_category_id", categoryId);
        return this.baseMapper.selectPage(pageParams, criteriaQuery);
    }

    @Override
    public List<Model> listByCategory(EgdUser egdUser, Long categoryId) {
        LambdaQueryWrapper<Model> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Model::getProjectCategoryId, categoryId);
        return super.list(queryWrapper);
    }

    @Override
    public IPage<Model> getPageByProject(EgdUser egdUser, Page<Model> page, Long projectId) {
        return this.modelMapper.getPageByProject(page, projectId);
    }

    @Override
    public List<Map<String, Object>> listModelData(EgdUser egdUser, Long id) {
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
    public PageResult getModelDataPage(EgdUser egdUser, Long id, PageParams pageParams) {
        Model model = super.getById(id);
        List<ModelMetaData> modelMetaDataList = this.modelMetaDataService.listByModelId(egdUser, id);
        if (null == model || null == modelMetaDataList || modelMetaDataList.size() == 0)
            throw new SweetMessageException("查找模型不存在，执行失败！");

        //******************************************************************
        // 计算需要显示的字段
        List<String> fieldList = pageParams.getFieldList();
        String sql;
        if (null == fieldList || fieldList.size() == 0)
            sql = this.getModelSelectSQL(model, modelMetaDataList);
        else {
            List<ModelMetaData> newModelMetaDataList = new ArrayList<>();
            for (String field : fieldList) {
                for (ModelMetaData modelMetaData : modelMetaDataList) {
                    if (modelMetaData.getColumnName().equals(field))
                        newModelMetaDataList.add(modelMetaData);
                }
            }
            if (newModelMetaDataList.size() == 0)
                throw new SweetMessageException("显示字段未指定，执行失败！");
            sql = this.getModelSelectSQL(model, newModelMetaDataList);
        }
        //******************************************************************

        try {
            PageResult pageResult = (PageResult) databaseQueryProviderService.preViewPageBySql(model.getDatabaseCode(), sql, pageParams);
            LinkedHashMap<String, Object> colMapping = new LinkedHashMap<>();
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
    public List<String> runScript(EgdUser egdUser, Long id) {
        ModelInterface modelInterface = this.modelInterfaceService.loadByModelId(egdUser, id);
        if (null == modelInterface)
            throw new SweetMessageException("查找模型不存在，执行失败！");
        ModelInterfaceRunDTO modelInterfaceRunDTO = new ModelInterfaceRunDTO();
        modelInterfaceRunDTO.setScript(modelInterface.getScript());
        modelInterfaceRunDTO.setRunArgs(modelInterface.getRunArgs());
        return this.runScript(egdUser, modelInterfaceRunDTO);
    }

    @Override
    @Transactional
    public DiScriptVO generateScript(EgdUser egdUser, Long id) {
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
        if (null == modelUpdatePolicy.getRepositoryId())
            throw new SweetMessageException("模型更新策略资源库未设置，执行失败！");
        String dirId = modelUpdatePolicy.getDirId();
        if (StrUtil.isEmpty(dirId))
            throw new SweetMessageException("模型更新策略资源目录未设置，执行失败！");
        String compareField = modelUpdatePolicy.getCompareField();
        if (StrUtil.isEmpty(compareField))
            throw new SweetMessageException("模型更新策略匹配列未设置，执行失败！");

        //******************************************************************
        try {
            this.scriptService.delModelScript(egdUser, id, Script.MODEL_SCRIPT_TYPE_UPDATE);
        } catch (Exception e) {
            throw new SweetMessageException("删除模型执行脚本失败！");
        }
        //******************************************************************

        //******************************************************************
        // 根据模型类型获取生成对象
        ModelDiScriptGenerateService modelDiScriptGenerateService = modelDiScriptGenerateServiceFactory.getGenerateService(model.getModelType());
        if (null == modelDiScriptGenerateService)
            throw new SweetMessageException("类型[" + model.getModelType() + "]未配置生成脚本实现，请检查代码！");
        DiScriptGenerationDTO diScriptGenerationDTO = modelDiScriptGenerateService.generate(egdUser, model, modelMetaDataList, modelUpdatePolicy);
        //******************************************************************

        try {
            // 支持分页时，将LIMIT参数加入到运行脚本中
            Map<String, String> scriptParams = new HashMap<>();
            // 设置运行参数
            List<ParameterDefinition> parameterDefinitionList = new ArrayList<>();
            // 添加默认运行参数
            parameterDefinitionList.add(new ParameterDefinition(Constant.SCRIPT_RUN_ARG_SCRIPT_ID, "", "运行脚本ID"));
            parameterDefinitionList.add(new ParameterDefinition(Constant.SCRIPT_RUN_ARG_LAST_EXECUTE_TIME, "", "上次执行时间"));
            parameterDefinitionList.add(new ParameterDefinition(Constant.SCRIPT_RUN_ARG_CUR_EXECUTE_TIME, "", "当前执行时间"));
            if (diScriptGenerationDTO.getSplitPage()) {
                if (null == diScriptGenerationDTO.getPageLimit() || 0 == diScriptGenerationDTO.getPageLimit().intValue())
                    throw new SweetMessageException("模型未配置分页记录数，配置错误！");
                scriptParams.put(Constant.SCRIPT_RUN_ARG_LIMIT, String.valueOf(diScriptGenerationDTO.getPageLimit().intValue()));
                // 添加分页时每页处理的记录数
                parameterDefinitionList.add(new ParameterDefinition(Constant.SCRIPT_RUN_ARG_LIMIT, "", "每页记录数"));
            }
            diScriptGenerationDTO.setParameterDefinitionList(parameterDefinitionList);
            // 生成脚本
            DiScriptVO diScriptVO = this.scriptProviderService.generation(diScriptGenerationDTO);
            // 添加脚本任务
            Script newScript = this.scriptService.addModelScript(egdUser, model.getId(), Script.MODEL_SCRIPT_TYPE_UPDATE,
                    modelUpdatePolicy.getRepositoryId(), diScriptVO.getScriptId(),
                    diScriptVO.getScriptName(), diScriptVO.getScriptType(), diScriptVO.getScriptPath(),
                    modelUpdatePolicy.getScriptQuartz(), modelUpdatePolicy.getRunLogLevel(), scriptParams);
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
    @Transactional
    public DiScriptVO validateScript(EgdUser egdUser, Long id) {
        Model model = super.getById(id);
        List<ModelMetaData> modelMetaDataList = this.modelMetaDataService.listByModelId(egdUser, id);
        if (null == model || null == modelMetaDataList || modelMetaDataList.size() == 0)
            throw new SweetMessageException("查找模型不存在，执行失败！");
        ModelTypeEnum modelTypeEnum = ModelTypeEnum.getEnum(model.getModelType());
        if (null == modelTypeEnum)
            throw new SweetMessageException("模型类型错误，请检查模型类型是否配置正确！");
        ModelValidatePolicy modelValidatePolicy = this.modelValidatePolicyService.loadByModelId(egdUser, id);
        if (null == modelValidatePolicy)
            throw new SweetMessageException("模型更新策略不存在，执行失败！");
        if (null == modelValidatePolicy.getRepositoryId())
            throw new SweetMessageException("模型更新策略资源库未设置，执行失败！");
        String dirId = modelValidatePolicy.getDirId();
        if (StrUtil.isEmpty(dirId))
            throw new SweetMessageException("模型更新策略资源目录未设置，执行失败！");

        //******************************************************************
        // 删除已经生成的资源库模型脚本和系统创建的定时任务模型脚本信息
        try {
            this.scriptService.delModelScript(egdUser, id, Script.MODEL_SCRIPT_TYPE_VALIDATE);
        } catch (Exception e) {
            throw new SweetMessageException("删除模型执行脚本失败！");
        }
        //******************************************************************

        DiScriptValidatorDTO diScriptValidatorDTO = new DiScriptValidatorDTO();
        diScriptValidatorDTO.setRepId(String.valueOf(modelValidatePolicy.getRepositoryId()));
        diScriptValidatorDTO.setDirId(modelValidatePolicy.getDirId());
        if (null != modelValidatePolicy.getPageLimit())
            diScriptValidatorDTO.setCommitSize(modelValidatePolicy.getPageLimit().intValue());
        diScriptValidatorDTO.setName("validate" + "_" + model.getId());

        //******************************************************************
        // 设置字段列
        List<String> fieldList = new ArrayList<>();
        modelMetaDataList.forEach(modelMetaData -> fieldList.add(modelMetaData.getColumnName()));
        diScriptValidatorDTO.setFieldList(fieldList);
        //******************************************************************

        //******************************************************************
        // 设置分页和计算总量SQL
        String etlSql = this.getModelSelectSQL(model, modelMetaDataList);
        diScriptValidatorDTO.setSql(etlSql);
        String etlPageSql = this.databaseService.getPageSql(model.getDatabaseCode(), etlSql);
        diScriptValidatorDTO.setPageSql(etlPageSql);
        String etlTotalSql = this.databaseService.getCountSql(model.getDatabaseCode(), etlSql);
        diScriptValidatorDTO.setTotalSql(etlTotalSql);
        //******************************************************************

        //******************************************************************
        // 设置字段校验规则列表
        List<FieldValidation> fieldValidationList = new ArrayList<>();
        List<ModelMetaDataRuleSaveDTO> modelMetaDataRuleSaveDTOList = modelMetaDataRuleService.listByModelId(egdUser, id, ModelMetaDataRule.RULE_TYPE_CHECK);
        if (null != modelMetaDataRuleSaveDTOList && modelMetaDataRuleSaveDTOList.size() != 0) {
            for (ModelMetaDataRuleSaveDTO modelMetaDataRuleSaveDTO : modelMetaDataRuleSaveDTOList) {
                // 查询规则信息
                RuleVO ruleVO = ruleService.getById(egdUser, modelMetaDataRuleSaveDTO.getRuleId());
                // 查询列信息
                ModelMetaData modelMetaData = null;
                for (ModelMetaData metaData : modelMetaDataList) {
                    if (modelMetaDataRuleSaveDTO.getColumnId().longValue() == metaData.getId().longValue())
                        modelMetaData = metaData;
                }
                if (null == ruleVO)
                    throw new SweetMessageException("配置规则[" + modelMetaDataRuleSaveDTO.getRuleId() + "]不存在!");
                if (null == modelMetaData)
                    throw new SweetMessageException("配置列[" + modelMetaDataRuleSaveDTO.getColumnId() + "]不存在!");
                // 校验名称
                String validateName = (StrUtil.isNotEmpty(modelMetaData.getColumnChineseName()) ? modelMetaData.getColumnChineseName() : modelMetaData.getColumnName())
                        + "_" + ruleVO.getRuleName();
                // 校验字段名称
                String validateFieldName = modelMetaData.getColumnName();
                // 校验错误编码
                String validateErrorCode = modelMetaDataRuleSaveDTO.getErrorCode();
                // 校验错误描述
                String validateErrorDescription = modelMetaDataRuleSaveDTO.getErrorDescription();
                // 参数信息
                Map<String, Object> paramMap = new HashMap<>();
                List<RuleParameterUpdateDTO> ruleParameterUpdateDTOList = ruleVO.getRuleParameterUpdateDTOList();
                List<ModelMetaDataRuleParameterSaveDTO> modelMetaDataRuleParameterSaveDTOList = modelMetaDataRuleSaveDTO
                        .getModelMetaDataRuleParameterSaveDTOList();
                if (null != modelMetaDataRuleParameterSaveDTOList && modelMetaDataRuleParameterSaveDTOList.size() != 0) {
                    for (ModelMetaDataRuleParameterSaveDTO modelMetaDataRuleParameterSaveDTO : modelMetaDataRuleParameterSaveDTOList) {
                        boolean isHave = false;
                        if (null != ruleParameterUpdateDTOList && ruleParameterUpdateDTOList.size() != 0) {
                            for (RuleParameterUpdateDTO ruleParameterUpdateDTO : ruleParameterUpdateDTOList) {
                                if (modelMetaDataRuleParameterSaveDTO.getParamId().longValue() == ruleParameterUpdateDTO.getId().longValue()) {
                                    paramMap.put(ruleParameterUpdateDTO.getParamCode(), modelMetaDataRuleParameterSaveDTO.getParamValue());
                                    isHave = true;
                                }
                            }
                        }
                        if (!isHave) {
                            throw new SweetMessageException("参数[" + modelMetaDataRuleParameterSaveDTO.getParamId() + "]参数配置不存在!");
                        }
                    }
                }
                // 根据类全路径，实例化并调用方法获取校验对象
                String ruleClassPath = ruleVO.getRuleClassPath();
                FieldValidationService fieldValidationService = ReflectUtil.newInstance(ruleClassPath);
                FieldValidation fieldValidation = fieldValidationService.getFieldValidate(validateName, validateFieldName,
                        validateErrorCode, validateErrorDescription, paramMap);
                fieldValidationList.add(fieldValidation);
            }
            diScriptValidatorDTO.setFieldValidationList(fieldValidationList);
        }
        //******************************************************************

        //******************************************************************
        // 设置校验数据连接
        Map<String, DatasourceDTO> datasourceDTOMap = new HashMap<>();
        // 设置数据中台数据库连接
        Database platformDatabase = this.databaseService.loadPlatformDatabase();
        if (null == platformDatabase)
            throw new SweetMessageException("数据中台数据库未配置，请在数据连接中配置！");
        datasourceDTOMap.put("platform", platformDatabase.toDatasourceDTO());
        // 设置校验数据连接
        Database targetDatabase = this.databaseService.loadByDataSourceCode(model.getDatabaseCode());
        if (null == targetDatabase)
            throw new SweetMessageException("模型目标数据库配置错误！");
        datasourceDTOMap.put("validate", targetDatabase.toDatasourceDTO());
        // 设置校验成功数据连接
        datasourceDTOMap.put("validateSuccess", targetDatabase.toDatasourceDTO());
        diScriptValidatorDTO.setValidateSuccessTableSchema(model.getTableSchema());
        diScriptValidatorDTO.setValidateSuccessTableName(model.getTableName() + "_success");
        // 设置校验失败数据连接
        datasourceDTOMap.put("validateFailed", targetDatabase.toDatasourceDTO());
        diScriptValidatorDTO.setValidateFailedTableSchema(model.getTableSchema());
        diScriptValidatorDTO.setValidateFailedTableName(model.getTableName() + "_error");

        diScriptValidatorDTO.setDatasourceDTOList(datasourceDTOMap);
        //******************************************************************

        try {
            // 支持分页时，将LIMIT参数加入到运行脚本中
            Map<String, String> scriptParams = new HashMap<>();
            // 设置运行参数
            List<ParameterDefinition> parameterDefinitionList = new ArrayList<>();
            // 添加默认运行参数
            parameterDefinitionList.add(new ParameterDefinition(Constant.SCRIPT_RUN_ARG_SCRIPT_ID, "", "运行脚本ID"));
            parameterDefinitionList.add(new ParameterDefinition(Constant.SCRIPT_RUN_ARG_LAST_EXECUTE_TIME, "", "上次执行时间"));
            parameterDefinitionList.add(new ParameterDefinition(Constant.SCRIPT_RUN_ARG_CUR_EXECUTE_TIME, "", "当前执行时间"));
            if (modelValidatePolicy.calSplitPage()) {
                if (null == modelValidatePolicy.getPageLimit() || 0 == modelValidatePolicy.getPageLimit().intValue())
                    throw new SweetMessageException("模型未配置分页记录数，配置错误！");
                scriptParams.put(Constant.SCRIPT_RUN_ARG_LIMIT, String.valueOf(modelValidatePolicy.getPageLimit().intValue()));
                // 添加分页时每页处理的记录数
                parameterDefinitionList.add(new ParameterDefinition(Constant.SCRIPT_RUN_ARG_LIMIT, "", "每页记录数"));
            }
            diScriptValidatorDTO.setParameterDefinitionList(parameterDefinitionList);
            DiScriptVO diScriptVO = this.scriptProviderService.generationValidate(diScriptValidatorDTO);
            // 添加脚本任务
            Script newScript = this.scriptService.addModelScript(egdUser, model.getId(), Script.MODEL_SCRIPT_TYPE_VALIDATE,
                    modelValidatePolicy.getRepositoryId(), diScriptVO.getScriptId(),
                    diScriptVO.getScriptName(), diScriptVO.getScriptType(), diScriptVO.getScriptPath(),
                    modelValidatePolicy.getScriptQuartz(), modelValidatePolicy.getRunLogLevel(), scriptParams);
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
    public RepositoryUrlInfo getEncryptionUrl(EgdUser egdUser, Long id, String modelScriptType) {
        Script script = this.scriptService.getModelScript(egdUser, id, modelScriptType);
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
     * TODO 待完善不同数据库生成分页
     * @param model
     * @param modelMetaDataList
     * @return
     */
    private String getModelSelectPageSQL(Model model, List<ModelMetaData> modelMetaDataList) {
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
        stringBuilder.append(" limit ${OFFSET}, ${LIMIT}");
        return stringBuilder.toString();
    }
}
