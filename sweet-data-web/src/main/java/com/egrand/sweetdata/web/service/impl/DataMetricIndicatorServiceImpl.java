package com.egrand.sweetdata.web.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.egrand.sweetdata.core.exception.SweetMessageException;
import com.egrand.sweetdata.core.provider.database.dto.DatasourceDTO;
import com.egrand.sweetdata.core.provider.execute.IExecuteFactory;
import com.egrand.sweetdata.core.provider.script.FieldValidation;
import com.egrand.sweetdata.core.provider.script.FieldValidationService;
import com.egrand.sweetdata.core.provider.script.ParameterDefinition;
import com.egrand.sweetdata.core.provider.script.ScriptProviderService;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptIndicatorDTO;
import com.egrand.sweetdata.core.provider.script.dto.DiScriptIndicatorRuleDTO;
import com.egrand.sweetdata.core.provider.script.vo.DiScriptVO;
import com.egrand.sweetdata.core.utils.Constant;
import com.egrand.sweetdata.core.utils.StringUtil;
import com.egrand.sweetdata.core.web.EgdUser;
import com.egrand.sweetdata.web.mapper.DataMetricIndicatorMapper;
import com.egrand.sweetdata.web.model.dto.*;
import com.egrand.sweetdata.web.model.entity.*;
import com.egrand.sweetdata.web.model.vo.RuleVO;
import com.egrand.sweetdata.web.service.*;
import com.egrand.sweetdata.web.service.schedule.ScriptSchedulerFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Array;
import java.util.*;


/**
 * 指标Service实现
 */
@Service
@Slf4j
public class DataMetricIndicatorServiceImpl  extends ServiceImpl<DataMetricIndicatorMapper, DataMetricIndicator> implements DataMetricIndicatorService {

    @Autowired
    private DataMetricIndicatorRuleService dataMetricIndicatorRuleService;

    @Autowired
    private DataMetricIndicatorPolicyService dataMetricIndicatorPolicyService;

    @Autowired
    private DataMetricRuleService dataMetricRuleService;

    @Autowired
    private ModelService modelService;

    @Autowired
    private ModelMetaDataService modelMetaDataService;

    @Autowired
    private DatabaseService databaseService;

    @Autowired
    private RuleService ruleService;

    @Autowired
    private ScriptProviderService scriptProviderService;

    @Autowired
    private QuartzService quartzService;

    @Autowired
    private ScriptSchedulerFactory scriptSchedulerFactory;

    @Autowired
    private ScriptService scriptService;

    @Autowired
    private IExecuteFactory executeFactory;

    @Override
    public DataMetricIndicator save(EgdUser egdUser, DataMetricIndicatorSaveDTO dataMetricIndicatorSaveDTO) {
        DataMetricIndicator dataMetricIndicator = BeanUtil.toBean(dataMetricIndicatorSaveDTO, DataMetricIndicator.class);
        dataMetricIndicator.setAddTime(new Date());
        dataMetricIndicator.setAddUser(egdUser.getId());
        dataMetricIndicator.setAddUserName(egdUser.getNickname());
        dataMetricIndicator.setEditTime(new Date());
        dataMetricIndicator.setEditUser(egdUser.getId());
        dataMetricIndicator.setEditUserName(egdUser.getNickname());
        super.save(dataMetricIndicator);
        // 保存指标规则
        List<DataMetricIndicatorRuleDTO> indicatorRuleList = dataMetricIndicatorSaveDTO.getIndicatorRuleList();
        if (null != indicatorRuleList && indicatorRuleList.size() > 0) {
            this.dataMetricIndicatorRuleService.save(dataMetricIndicator.getId(), indicatorRuleList);
        }
        // TODO 更新指标策略，写死部分参数
        DataMetricIndicatorPolicySaveDTO dataMetricIndicatorPolicySaveDTO = new DataMetricIndicatorPolicySaveDTO();
        dataMetricIndicatorPolicySaveDTO.setRunPolicy("cycle");
        dataMetricIndicatorPolicySaveDTO.setRunLogLevel("Detailed");
        dataMetricIndicatorPolicySaveDTO.setSplitPage(1);
        dataMetricIndicatorPolicySaveDTO.setPageLimit(50);
        dataMetricIndicatorPolicySaveDTO.setScriptQuartzCron(dataMetricIndicator.getScheduleConf());
        this.dataMetricIndicatorPolicyService.saveOrUpdateDataMetricIndicatorPolicy(egdUser, dataMetricIndicator.getId(), dataMetricIndicatorPolicySaveDTO);
        return dataMetricIndicator;
    }

    @Override
    public Boolean update(EgdUser egdUser, Long id, DataMetricIndicatorUpdateDTO dataMetricIndicatorUpdateDTO) {
        DataMetricIndicator dataMetricIndicator = super.getById(id);
        if (dataMetricIndicator == null) {
            throw new SweetMessageException("指标不存在");
        }
        dataMetricIndicator.setEditTime(new Date());
        dataMetricIndicator.setEditUser(egdUser.getId());
        dataMetricIndicator.setEditUserName(egdUser.getNickname());
        BeanUtil.copyProperties(dataMetricIndicatorUpdateDTO, dataMetricIndicator, new CopyOptions().setIgnoreNullValue(true));
        super.updateById(dataMetricIndicator);
        // 更新指标规则
        List<DataMetricIndicatorRuleDTO> indicatorRuleList = dataMetricIndicatorUpdateDTO.getIndicatorRuleList();
        if (null != indicatorRuleList && indicatorRuleList.size() > 0) {
            this.dataMetricIndicatorRuleService.deleteByIndicatorId(dataMetricIndicator.getId());
            this.dataMetricIndicatorRuleService.save(dataMetricIndicator.getId(), indicatorRuleList);
        }
        // TODO 更新指标策略，写死部分参数
        this.dataMetricIndicatorPolicyService.removeByIndicatorId(egdUser, dataMetricIndicator.getId());
        DataMetricIndicatorPolicySaveDTO dataMetricIndicatorPolicySaveDTO = new DataMetricIndicatorPolicySaveDTO();
        dataMetricIndicatorPolicySaveDTO.setRunPolicy("cycle");
        dataMetricIndicatorPolicySaveDTO.setRunLogLevel("Detailed");
        dataMetricIndicatorPolicySaveDTO.setSplitPage(1);
        dataMetricIndicatorPolicySaveDTO.setPageLimit(50);
        dataMetricIndicatorPolicySaveDTO.setScriptQuartzCron(dataMetricIndicator.getScheduleConf());
        this.dataMetricIndicatorPolicyService.saveOrUpdateDataMetricIndicatorPolicy(egdUser, dataMetricIndicator.getId(), dataMetricIndicatorPolicySaveDTO);
        return true;
    }

    @Override
    public Boolean delete(EgdUser egdUser, List<Long> ids) {
        if (null == ids || ids.size() == 0)
            return true;
        ids.forEach(id -> {
            super.getById(id);
            this.dataMetricIndicatorRuleService.deleteByIndicatorId(id);
            this.dataMetricIndicatorPolicyService.removeByIndicatorId(egdUser, id);
        });
        return super.removeByIds(ids);
    }

    @Override
    public List<DataMetricIndicator> list(EgdUser egdUser) {
        return super.list();
    }

    @Override
    public IPage<DataMetricIndicator> page(EgdUser egdUser, Page<DataMetricIndicator> page, Long categoryId) {
        LambdaQueryWrapper<DataMetricIndicator> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(DataMetricIndicator::getIndicatorCategoryId);
        if (null != categoryId)
            queryWrapper.eq(DataMetricIndicator::getIndicatorCategoryId, categoryId);
        return this.baseMapper.selectPage(page, queryWrapper);
    }

    @Override
    public DiScriptVO indicatorScript(EgdUser egdUser, Long id) {
        DataMetricIndicator dataMetricIndicator = this.getById(id);
        List<DataMetricIndicatorRuleDTO> dataMetricIndicatorRuleDTOList = this.dataMetricIndicatorRuleService.listByIndicatorId(id);
        if (null == dataMetricIndicator || null == dataMetricIndicatorRuleDTOList || dataMetricIndicatorRuleDTOList.size() == 0)
            throw new SweetMessageException("指标或指标规则不存在，执行失败！");
        DataMetricIndicatorPolicy dataMetricIndicatorPolicy = this.dataMetricIndicatorPolicyService.loadByIndicatorId(egdUser, id);
        if (null == dataMetricIndicatorPolicy)
            throw new SweetMessageException("指标更新策略不存在，执行失败！");
        if (null == dataMetricIndicatorPolicy.getRepositoryId())
            throw new SweetMessageException("指标更新策略资源库未设置，执行失败！");
        String dirId = dataMetricIndicatorPolicy.getDirId();
        if (StrUtil.isEmpty(dirId))
            throw new SweetMessageException("模型更新策略资源目录未设置，执行失败！");

        //******************************************************************
        // 删除已经生成的资源库模型脚本和系统创建的定时任务模型脚本信息
        try {
            this.scriptService.delModelScript(egdUser, id, Script.MODEL_SCRIPT_TYPE_INDICATOR);
        } catch (Exception e) {
            throw new SweetMessageException("删除模型执行脚本失败！");
        }

        //******************************************************************
        // 构建指标脚本DTO
        DiScriptIndicatorDTO diScriptIndicatorDTO = new DiScriptIndicatorDTO();
        if (StrUtil.isNotEmpty(dataMetricIndicatorPolicy.getFields()))
            diScriptIndicatorDTO.setFieldList(Arrays.asList(dataMetricIndicatorPolicy.getFields().split(",")));
        if (StrUtil.isNotEmpty(dataMetricIndicatorPolicy.getPkFields()))
            diScriptIndicatorDTO.setPkFieldList(Arrays.asList(dataMetricIndicatorPolicy.getPkFields().split(",")));
        diScriptIndicatorDTO.setRepId(String.valueOf(dataMetricIndicatorPolicy.getRepositoryId()));
        diScriptIndicatorDTO.setDirId(dataMetricIndicatorPolicy.getDirId());
        if (null != dataMetricIndicatorPolicy.getPageLimit())
            diScriptIndicatorDTO.setCommitSize(dataMetricIndicatorPolicy.getPageLimit().intValue());
        diScriptIndicatorDTO.setName("indicator" + "_" + id);

        // 设置数据中台数据库连接
        Database platformDatabase = this.databaseService.loadPlatformDatabase();
        if (null == platformDatabase)
            throw new SweetMessageException("数据中台数据库未配置，请在数据连接中配置！");
        diScriptIndicatorDTO.setPlatformDatabase(platformDatabase.toDatasourceDTO());

        // 设置校验成功/失败表空间和表名
        diScriptIndicatorDTO.setValidateSuccessTableSchema("");
        diScriptIndicatorDTO.setValidateSuccessTableName("egd_data_metric_indicator_rule_result_success");
        diScriptIndicatorDTO.setValidateFailedTableSchema("");
        diScriptIndicatorDTO.setValidateFailedTableName("egd_data_metric_indicator_rule_result");

        // 设置指标规则参数
        List<DiScriptIndicatorRuleDTO> diScriptIndicatorRuleDTOList = new ArrayList<>();
        dataMetricIndicatorRuleDTOList.forEach(ruleDTO -> {
            DiScriptIndicatorRuleDTO diScriptIndicatorRuleDTO = new DiScriptIndicatorRuleDTO();
            DataMetricRule dataMetricRule = this.dataMetricRuleService.getById(ruleDTO.getRuleId());
            Model model = this.modelService.getById(dataMetricRule.getModelId());
            List<ModelMetaData> modelMetaDataList = this.modelMetaDataService.listByModelId(egdUser, model.getId());
            if (null == model || null == modelMetaDataList || modelMetaDataList.size() == 0)
                throw new SweetMessageException("查找模型不存在，执行失败！");
            //******************************************************************
            // 设置分页和计算总量SQL
            String etlSql = this.modelService.getModelSelectSQL(model, modelMetaDataList);
            diScriptIndicatorRuleDTO.setSql(etlSql);
            String etlPageSql = this.databaseService.getPageSql(model.getDatabaseCode(), etlSql);
            diScriptIndicatorRuleDTO.setPageSql(etlPageSql);
            String etlTotalSql = this.databaseService.getCountSql(model.getDatabaseCode(), etlSql);
            diScriptIndicatorRuleDTO.setTotalSql(etlTotalSql);
            //******************************************************************

            //******************************************************************
            // 设置字段校验规则列表
            // 查询列信息
            ModelMetaData modelMetaData = null;
            for (ModelMetaData metaData : modelMetaDataList) {
                if (dataMetricRule.getColumnId().longValue() == metaData.getId().longValue())
                    modelMetaData = metaData;
            }
            if (null == modelMetaData)
                throw new SweetMessageException("配置列[" + dataMetricRule.getColumnId() + "]不存在!");
            LinkedList<List<FieldValidation>> fieldValidationLinkedList = new LinkedList<>();

            //******************************************************************
            List<FieldValidation> fieldCheckValidationList = new ArrayList<>();
            // 构建字段类型
            Map<String, Object> checkFieldTypeParamMap = new HashMap<>();
            checkFieldTypeParamMap.put("dataType", modelMetaData.getColumnType());
            FieldValidationService checkFieldTypeValidationService = ReflectUtil.newInstance("com.egrand.sweetdata.core.provider.script.validate.CheckFieldType");
            fieldCheckValidationList.add(checkFieldTypeValidationService.getFieldValidate("值类型校验", modelMetaData.getColumnName(), modelMetaData.getColumnType(),
                    "", "", checkFieldTypeParamMap));
            // 构建值校验规则
            if (StrUtil.isNotEmpty(dataMetricRule.getColumnDict())) {
                Map<String, Object> checkFieldAllowedValuesParamMap = new HashMap<>();
                checkFieldAllowedValuesParamMap.put("allowedValues", String.join(",", JSONUtil.toList(dataMetricRule.getColumnDict(), String.class).toArray(new String[0])));
                FieldValidationService checkFieldAllowedValuesValidationService = ReflectUtil.newInstance("com.egrand.sweetdata.core.provider.script.validate.CheckFieldAllowedValues");
                fieldCheckValidationList.add(checkFieldAllowedValuesValidationService.getFieldValidate("允许值校验", modelMetaData.getColumnName(), modelMetaData.getColumnType(),
                        "", "", checkFieldAllowedValuesParamMap));
            }
            fieldValidationLinkedList.add(fieldCheckValidationList);
            //******************************************************************

            List<DataMetricIndicatorRuleConditionDTO> dataMetricIndicatorRuleConditionDTOList = ruleDTO.getIndicatorRuleConditionList();
            int i = 1;
            List<FieldValidation> fieldValidationList = new ArrayList<>();
            for (DataMetricIndicatorRuleConditionDTO dataMetricIndicatorRuleConditionDTO : dataMetricIndicatorRuleConditionDTOList) {
                // 校验名称
                String validateName = "检验条件" + i;
                // 校验字段名称
                String validateFieldName = modelMetaData.getColumnName();
                // 校验字段类型
                String validateFieldType = modelMetaData.getColumnType();
                // 加扣分(0:加分;1:扣分)
                Integer scoreType = dataMetricIndicatorRuleConditionDTO.getScoreType();
                // 分值
                float score = dataMetricIndicatorRuleConditionDTO.getScore();
                // 加扣分原因
                String scoreReason = dataMetricIndicatorRuleConditionDTO.getScoreReason();
                // 问题描述
                String reasonDescribe = dataMetricIndicatorRuleConditionDTO.getReasonDescribe();
                // 处置指引
                String disposalGuide = dataMetricIndicatorRuleConditionDTO.getDisposalGuide();

                // 计算错误编码及描述
                String errorCode = "";
                String errorDescription = "";
                if (dataMetricIndicator.getIndicatorType() == DataMetricIndicator.KH_INDICATOR_TYPE) {
                    errorCode = id + "$" + ruleDTO.getRuleId() + "$" + dataMetricIndicator.getLinkIndicatorId() + "$" + (0 == scoreType ? score : -score);
                    errorDescription = scoreReason;
                }
                if (dataMetricIndicator.getIndicatorType() == DataMetricIndicator.JD_INDICATOR_TYPE) {
                    errorCode = reasonDescribe;
                    errorDescription = disposalGuide;
                }

                //******************************************************************
                // 构建字段校验规则实体
                // 1--查询规则信息
                RuleVO ruleVO = ruleService.getById(egdUser, dataMetricIndicatorRuleConditionDTO.getCheckRuleId());
                if (null == ruleVO)
                    throw new SweetMessageException("配置规则[" + dataMetricIndicatorRuleConditionDTO.getCheckRuleId() + "]不存在!");
                // 2--参数信息
                Map<String, Object> paramMap = new HashMap<>();
                List<RuleParameterUpdateDTO> ruleParameterUpdateDTOList = ruleVO.getRuleParameterUpdateDTOList();
                String checkRuleParam = dataMetricIndicatorRuleConditionDTO.getCheckRuleParam();
                if (StrUtil.isNotEmpty(checkRuleParam)) {
                    JSONObject checkRuleParamJson = JSONUtil.parseObj(checkRuleParam);
                    checkRuleParamJson.forEach((key, value) -> {
                        boolean isHave = false;
                        if (null != ruleParameterUpdateDTOList && ruleParameterUpdateDTOList.size() != 0) {
                            for (RuleParameterUpdateDTO ruleParameterUpdateDTO : ruleParameterUpdateDTOList) {
                                if (ruleParameterUpdateDTO.getParamCode().equalsIgnoreCase(key)) {
                                    paramMap.put(ruleParameterUpdateDTO.getParamCode(), value);
                                    isHave = true;
                                }
                            }
                        }
                        if (!isHave) {
                            throw new SweetMessageException("参数[" + key + "]参数配置不存在!");
                        }
                    });
                }
                // 3--根据类全路径，实例化并调用方法获取校验对象
                String ruleClassPath = ruleVO.getRuleClassPath();
                FieldValidationService fieldValidationService = ReflectUtil.newInstance(ruleClassPath);
                FieldValidation fieldValidation = fieldValidationService.getFieldValidate(validateName, validateFieldName, validateFieldType,
                        errorCode, errorDescription, paramMap);
                fieldValidationList.add(fieldValidation);
                //******************************************************************
                i++;
            }
            fieldValidationLinkedList.add(fieldValidationList);
            diScriptIndicatorRuleDTO.setFieldValidationList(fieldValidationLinkedList);
            //******************************************************************

            //******************************************************************
            // 设置指标规则数据连接
            Database targetDatabase = this.databaseService.loadByDataSourceCode(model.getDatabaseCode());
            if (null == targetDatabase)
                throw new SweetMessageException("指标规则数据连接配置错误！");
            diScriptIndicatorRuleDTO.setRuleDatasource(targetDatabase.toDatasourceDTO());
            //******************************************************************
            diScriptIndicatorRuleDTOList.add(diScriptIndicatorRuleDTO);
        });
        diScriptIndicatorDTO.setDiScriptIndicatorRuleDTOList(diScriptIndicatorRuleDTOList);

        try {
            // 支持分页时，将LIMIT参数加入到运行脚本中
            Map<String, String> scriptParams = new HashMap<>();
            // 设置运行参数
            List<ParameterDefinition> parameterDefinitionList = new ArrayList<>();
            // 添加默认运行参数
            parameterDefinitionList.add(new ParameterDefinition(Constant.SCRIPT_RUN_ARG_SCRIPT_ID, "", "运行脚本ID"));
            parameterDefinitionList.add(new ParameterDefinition(Constant.SCRIPT_RUN_ARG_LAST_EXECUTE_TIME, "", "上次执行时间"));
            parameterDefinitionList.add(new ParameterDefinition(Constant.SCRIPT_RUN_ARG_CUR_EXECUTE_TIME, "", "当前执行时间"));
            if (dataMetricIndicatorPolicy.calSplitPage()) {
                if (null == dataMetricIndicatorPolicy.getPageLimit() || 0 == dataMetricIndicatorPolicy.getPageLimit().intValue())
                    throw new SweetMessageException("模型未配置分页记录数，配置错误！");
                scriptParams.put(Constant.SCRIPT_RUN_ARG_LIMIT, String.valueOf(dataMetricIndicatorPolicy.getPageLimit().intValue()));
                // 添加分页时每页处理的记录数
                parameterDefinitionList.add(new ParameterDefinition(Constant.SCRIPT_RUN_ARG_LIMIT, "", "每页记录数"));
            }
            diScriptIndicatorDTO.setParameterDefinitionList(parameterDefinitionList);
            // 生成指标脚本
            DiScriptVO diScriptVO = this.scriptProviderService.generationIndicator(diScriptIndicatorDTO);
            // 添加脚本任务
            Script newScript = this.scriptService.addModelScript(egdUser, dataMetricIndicator.getId(), Script.MODEL_SCRIPT_TYPE_INDICATOR,
                    dataMetricIndicatorPolicy.getRepositoryId(), diScriptVO.getScriptId(),
                    diScriptVO.getScriptName(), diScriptVO.getScriptType(), diScriptVO.getScriptPath(),
                    diScriptVO.getScriptExtendedSetting(),
                    null, dataMetricIndicatorPolicy.getScriptQuartzCron(), dataMetricIndicatorPolicy.getRunLogLevel(), scriptParams);
            // 添加定时任务
            if (null != newScript) {
                if (null != newScript.getScriptQuartz()) {
                    // 查询定时策略
                    Quartz quartz = this.quartzService.getById(newScript.getScriptQuartz());
                    if (quartz != null) {
                        if (StringUtil.hasText(quartz.getQuartzCron())) {
                            // 添加定时任务
                            this.scriptSchedulerFactory.addCronJob(newScript, quartz.getQuartzCron());
                        }
                    }
                } else if(StrUtil.isNotEmpty(newScript.getScriptQuartzCron())) {
                    // 添加定时任务
                    this.scriptSchedulerFactory.addCronJob(newScript, newScript.getScriptQuartzCron());
                }
            }
            return diScriptVO;
        } catch (Exception e) {
            throw new SweetMessageException(e.getMessage());
        }
    }

    @Override
    public Boolean runIndicatorScript(EgdUser egdUser, Long id) {
        Script script = this.scriptService.getModelScript(egdUser, id, Script.MODEL_SCRIPT_TYPE_INDICATOR);
        if (null == script)
            throw new SweetMessageException("未找到执行的脚本任务，执行错误！");
        Map<String, String> runArgMap = new HashMap<>();
        Date curDate = new Date();
        runArgMap.put(Constant.SCRIPT_RUN_ARG_CUR_EXECUTE_TIME, DateUtil.formatDateTime(curDate));
        runArgMap.putAll(this.scriptService.getModelRunArg(egdUser, script));
        this.executeFactory.execute(script, runArgMap, curDate, null);
        return true;
    }
}
