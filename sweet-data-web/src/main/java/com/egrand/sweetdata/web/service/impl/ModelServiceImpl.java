package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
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
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.mybatis.CriteriaQuery;
import com.egrand.sweetdata.core.provider.database.service.DataBaseProviderService;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.ModelMapper;
import com.egrand.sweetdata.core.page.PageParams;
import com.egrand.sweetdata.web.model.RepositoryUrlInfo;
import com.egrand.sweetdata.web.model.dto.*;
import com.egrand.sweetdata.web.model.entity.*;
import com.egrand.sweetdata.web.model.vo.ModelVO;
import com.egrand.sweetdata.web.service.*;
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
    private DataBaseProviderService dataBaseProviderService;

    @Autowired
    private SweetApiExecutor sweetApiExecutor;

    @Autowired
    private ModelUpdatePolicyService modelUpdatePolicyService;

    @Autowired
    private ScriptService scriptService;

    @Autowired
    private RepositoryService repositoryService;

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
    public List<String> runScript(EgdUser egdUser, ModelInterfaceRunDTO modelInterfaceRunDTO) {
        String script = modelInterfaceRunDTO.getScript();
        String runArgs = modelInterfaceRunDTO.getRunArgs();
        if (StrUtil.isEmpty(script))
            throw new SweetMessageException("模型脚本为空，执行失败！");
        try {
            Object result;
            if (StrUtil.isEmpty(runArgs))
                result = this.sweetApiExecutor.execute(script);
            else
                result = this.sweetApiExecutor.execute(modelInterfaceRunDTO.getScript(), JSONUtil.toBean(JSONUtil.parseObj(runArgs), Map.class));
            if (result instanceof PageResult) {
                PageResult pageResult = (PageResult) result;
                if (null == result || null == pageResult.getRecords() || pageResult.getRecords().size() == 0)
                    return new ArrayList<>();
                List<Map<String, Object>> records = pageResult.getRecords();
                return new ArrayList<>(records.get(0).keySet());
            } else if(result instanceof ArrayList) {
                ArrayList arrayResult = (ArrayList) result;
                if (null == arrayResult || arrayResult.size() == 0)
                    return new ArrayList<>();
                return new ArrayList<>(((LinkedHashMap)arrayResult.get(0)).keySet());
            }
            return new ArrayList<>();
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
    public Result runScript(Long id, Map<String, Object> parameters) {
        ModelInterface modelInterface = this.modelInterfaceService.loadByModelId(null, id);
        if (null == modelInterface)
            throw new SweetMessageException("查找模型不存在，执行失败！");
        String script = modelInterface.getScript();
        String runArgs = modelInterface.getRunArgs();
        if (StrUtil.isEmpty(script))
            throw new SweetMessageException("模型脚本为空，执行失败！");
        try {
            Map<String, Object> runParameters = new HashMap<>();
            if (StrUtil.isNotEmpty(runArgs))
                runParameters.putAll(JSONUtil.toBean(JSONUtil.parseObj(runArgs), Map.class));
            if (null != parameters && parameters.size() > 0)
                runParameters.putAll(parameters);
            Object result = this.sweetApiExecutor.execute(script, runParameters);
            if (result instanceof Integer) {
                return Result.ok((Integer) result);
            } else if(result instanceof PageResult) {
                PageResult pageResult = (PageResult) result;
                if (null == pageResult || null == pageResult.getRecords() || pageResult.getRecords().size() == 0)
                    return Result.ok();
                return Result.ok(pageResult.getRecords());
            } else if (result instanceof ArrayList) {
                ArrayList arrayResult = (ArrayList) result;
                if (null == arrayResult || arrayResult.size() == 0)
                    return Result.ok();
                return Result.ok(arrayResult);
            }
            return Result.ok();
        }
        catch (Exception e) {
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

    @Override
    public String getModelSelectSQL(Model model, List<ModelMetaData> modelMetaDataList) {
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
}
