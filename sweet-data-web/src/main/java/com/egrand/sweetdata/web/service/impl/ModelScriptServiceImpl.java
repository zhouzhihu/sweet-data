package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.egrand.sweetdata.core.enums.ModelTypeEnum;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.egrand.sweetdata.core.provider.execute.IExecuteFactory;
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
import com.egrand.sweetdata.web.mapper.ScriptMonitorMapper;
import com.egrand.sweetdata.web.mapper.ScriptRecordMapper;
import com.egrand.sweetdata.web.model.dto.ModelMetaDataRuleParameterSaveDTO;
import com.egrand.sweetdata.web.model.dto.ModelMetaDataRuleSaveDTO;
import com.egrand.sweetdata.web.model.dto.RuleParameterUpdateDTO;
import com.egrand.sweetdata.web.model.entity.*;
import com.egrand.sweetdata.web.model.vo.RuleVO;
import com.egrand.sweetdata.web.service.*;
import com.egrand.sweetdata.web.service.factory.ModelDiScriptGenerateService;
import com.egrand.sweetdata.web.service.factory.ModelDiScriptGenerateServiceFactory;
import com.egrand.sweetdata.web.service.schedule.ScriptSchedulerFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 模型脚本服务接口实现
 */
@Service
@Slf4j
public class ModelScriptServiceImpl implements ModelScriptService {

    @Autowired
    private ScriptService scriptService;

    @Autowired
    private ModelService modelService;

    @Autowired
    private ModelMetaDataService modelMetaDataService;

    @Autowired
    private ModelUpdatePolicyService modelUpdatePolicyService;

    @Autowired
    private ModelDiScriptGenerateServiceFactory modelDiScriptGenerateServiceFactory;

    @Autowired
    private ScriptProviderService scriptProviderService;

    @Autowired
    private QuartzService quartzService;

    @Autowired
    private ScriptSchedulerFactory scriptSchedulerFactory;

    @Autowired
    private ModelValidatePolicyService modelValidatePolicyService;

    @Autowired
    private ModelMetaDataRuleService modelMetaDataRuleService;

    @Autowired
    private DatabaseService databaseService;

    @Autowired
    private RuleService ruleService;

    @Autowired
    private IExecuteFactory executeFactory;

    @Autowired
    private ScriptMonitorMapper scriptMonitorMapper;

    @Autowired
    private ScriptRecordMapper scriptRecordMapper;

    @Override
    @Transactional
    public DiScriptVO generateScript(EgdUser egdUser, Long id) {
        Model model = this.modelService.getById(id);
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
        Model model = this.modelService.getById(id);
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
        String etlSql = this.modelService.getModelSelectSQL(model, modelMetaDataList);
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
    public Script getModelScript(EgdUser egdUser, Long id, String modelScriptType) {
        return this.scriptService.getModelScript(egdUser, id, modelScriptType);
    }

    @Override
    public Boolean runModelScript(EgdUser egdUser, Long id, String modelScriptType) {
        // 查询转换信息
        Script script = this.getModelScript(egdUser, id, modelScriptType);
        if (null == script)
            throw new SweetMessageException("未找到执行的脚本任务，执行错误！");
        Map<String, String> runArgMap = new HashMap<>();
        runArgMap.put(Constant.SCRIPT_RUN_ARG_SCRIPT_ID, String.valueOf(script.getId()));
        ScriptMonitor kScriptMonitor = this.scriptMonitorMapper.selectBySid(script.getId());
        if (kScriptMonitor == null) {
            kScriptMonitor = new ScriptMonitor();
            kScriptMonitor.setMonitorFail(0);
            kScriptMonitor.setMonitorSuccess(0);
            kScriptMonitor.setMonitorScriptId(script.getId());
            kScriptMonitor.setAddTime(new Date());
            kScriptMonitor.setAddUser(egdUser.getId());
            kScriptMonitor.setEditTime(new Date());
            kScriptMonitor.setEditUser(egdUser.getId());
            scriptMonitorMapper.insert(kScriptMonitor);
            runArgMap.put(Constant.SCRIPT_RUN_ARG_LAST_EXECUTE_TIME, "");
        } else {
            kScriptMonitor.setEditTime(new Date());
            kScriptMonitor.setEditUser(egdUser.getId());
            scriptMonitorMapper.updateById(kScriptMonitor);
            runArgMap.put(Constant.SCRIPT_RUN_ARG_LAST_EXECUTE_TIME,
                    null != kScriptMonitor.getLastExecuteTime() ?  DateUtil.formatDateTime(kScriptMonitor.getLastExecuteTime()) : "");
        }
        // 执行参数加入到 job 中
        String scriptParams = script.getScriptParams();
        if (!StringUtils.isEmpty(scriptParams)) {
            Map jsonToMap = JSON.parseObject(scriptParams);
            runArgMap.putAll(jsonToMap);
        }
        Date curDate = new Date();
        runArgMap.put(Constant.SCRIPT_RUN_ARG_CUR_EXECUTE_TIME, DateUtil.formatDateTime(curDate));
        this.executeFactory.execute(script, runArgMap, curDate, null);
        return true;
    }

    @Override
    public ScriptMonitor getModelScriptMonitor(EgdUser egdUser, Long id, String modelScriptType) {
        // 查询转换信息
        Script script = this.getModelScript(egdUser, id, modelScriptType);
        if (null == script)
            return null;
        return this.scriptMonitorMapper.selectBySid(script.getId());
    }

    @Override
    public IPage<ScriptRecord> getPageByScriptId(EgdUser egdUser, Long id, Page<ScriptRecord> page, String modelScriptType) {
        // 查询转换信息
        Script script = this.getModelScript(egdUser, id, modelScriptType);
        if (null == script)
            return null;
        ScriptRecord scriptRecord = new ScriptRecord();
        scriptRecord.setRecordScriptId(script.getId());
        return this.scriptRecordMapper.selectPageByScriptId(script.getId(), page);
    }
}
